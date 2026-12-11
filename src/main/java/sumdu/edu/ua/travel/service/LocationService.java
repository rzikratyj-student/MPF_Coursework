package sumdu.edu.ua.travel.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sumdu.edu.ua.travel.domain.Location;
import sumdu.edu.ua.travel.domain.TravelPlan;
import sumdu.edu.ua.travel.repository.LocationRepository;
import sumdu.edu.ua.travel.repository.TravelPlanRepository;

import java.util.List;
import java.util.UUID;

@Service
public class LocationService {

    private static final Logger log = LoggerFactory.getLogger(LocationService.class);

    private final LocationRepository locations;
    private final TravelPlanRepository plans;
    private final PlanService planService;

    public LocationService(LocationRepository locations, TravelPlanRepository plans, PlanService planService) {
        this.locations = locations;
        this.plans = plans;
        this.planService = planService;
    }

    @Transactional(readOnly = true)
    public Location getForEdit(UUID id, Actor actor) {
        Location location = find(id);
        planService.checkCanEdit(location.getPlan(), actor);
        location.getPlan().getTitle();
        return location;
    }

    @Transactional
    public Location add(UUID planId, Actor actor, LocationData data) {
        TravelPlan plan = plans.findForUpdate(planId)
                .orElseThrow(() -> new NotFoundException("План не знайдено"));
        planService.checkCanEdit(plan, actor);
        checkRules(data);
        int order = locations.maxOrder(planId) + 1;
        Location location = new Location(plan, order);
        apply(location, data);
        Location saved = locations.save(location);
        plan.touch();
        log.info("Location '{}' added to plan {} as #{} by {}", saved.getName(), planId, order, actor.username());
        return saved;
    }

    @Transactional
    public Location update(UUID id, Actor actor, LocationData data) {
        Location location = find(id);
        planService.checkCanEdit(location.getPlan(), actor);
        if (data.version() == null || !data.version().equals(location.getVersion())) {
            throw new VersionConflictException(
                    "Цю локацію вже змінив хтось інший. Перегляньте актуальні дані і внесіть зміни ще раз.",
                    location.getPlan().getId());
        }
        checkRules(data);
        apply(location, data);
        location.getPlan().touch();
        location.getPlan().getId();
        log.info("Location {} updated by {}", id, actor.username());
        return location;
    }

    @Transactional
    public UUID delete(UUID id, Actor actor) {
        Location location = find(id);
        TravelPlan plan = plans.findForUpdate(location.getPlan().getId())
                .orElseThrow(() -> new NotFoundException("План не знайдено"));
        planService.checkCanEdit(plan, actor);
        int removedOrder = location.getVisitOrder();
        plan.getLocations().remove(location);
        locations.delete(location);
        locations.flush();
        for (Location l : locations.findByPlanIdOrderByVisitOrderAsc(plan.getId())) {
            if (l.getVisitOrder() > removedOrder) {
                l.setVisitOrder(l.getVisitOrder() - 1);
                locations.flush();
            }
        }
        plan.touch();
        log.info("Location '{}' removed from plan {} by {}", location.getName(), plan.getId(), actor.username());
        return plan.getId();
    }

    @Transactional
    public UUID move(UUID id, Actor actor, boolean up) {
        Location location = find(id);
        TravelPlan plan = plans.findForUpdate(location.getPlan().getId())
                .orElseThrow(() -> new NotFoundException("План не знайдено"));
        planService.checkCanEdit(plan, actor);
        List<Location> all = locations.findByPlanIdOrderByVisitOrderAsc(plan.getId());
        int index = all.indexOf(location);
        int other = up ? index - 1 : index + 1;
        if (index < 0 || other < 0 || other >= all.size()) {
            return plan.getId();
        }
        Location neighbour = all.get(other);
        int a = location.getVisitOrder();
        int b = neighbour.getVisitOrder();
        location.setVisitOrder(all.get(all.size() - 1).getVisitOrder() + 1);
        locations.flush();
        neighbour.setVisitOrder(a);
        locations.flush();
        location.setVisitOrder(b);
        locations.flush();
        plan.touch();
        log.info("Location '{}' moved {} in plan {}", location.getName(), up ? "up" : "down", plan.getId());
        return plan.getId();
    }

    static void checkRules(LocationData data) {
        if (data.name() == null || data.name().isBlank()) {
            throw new BusinessRuleException("Назва локації обов'язкова");
        }
        if ((data.latitude() == null) != (data.longitude() == null)) {
            throw new BusinessRuleException("Вкажіть і широту, і довготу, або залиште обидва поля порожніми");
        }
        if (data.arrival() != null && data.departure() != null && data.departure().isBefore(data.arrival())) {
            throw new BusinessRuleException("Виїзд не може бути раніше за прибуття");
        }
        if (data.budget() != null && data.budget().signum() < 0) {
            throw new BusinessRuleException("Бюджет не може бути від'ємним");
        }
    }

    private Location find(UUID id) {
        return locations.findById(id).orElseThrow(() -> new NotFoundException("Локацію не знайдено"));
    }

    private static void apply(Location l, LocationData d) {
        l.setName(d.name().trim());
        l.setAddress(blankToNull(d.address()));
        l.setLatitude(d.latitude());
        l.setLongitude(d.longitude());
        l.setArrivalDate(Zones.toOffset(d.arrival()));
        l.setDepartureDate(Zones.toOffset(d.departure()));
        l.setBudget(d.budget());
        l.setNotes(blankToNull(d.notes()));
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
