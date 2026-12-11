package sumdu.edu.ua.travel.service;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sumdu.edu.ua.travel.domain.AppUser;
import sumdu.edu.ua.travel.domain.Location;
import sumdu.edu.ua.travel.domain.TravelPlan;
import sumdu.edu.ua.travel.repository.AppUserRepository;
import sumdu.edu.ua.travel.repository.TravelPlanRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static sumdu.edu.ua.travel.repository.PlanSpecifications.budgetAtMost;
import static sumdu.edu.ua.travel.repository.PlanSpecifications.endsBefore;
import static sumdu.edu.ua.travel.repository.PlanSpecifications.inCurrency;
import static sumdu.edu.ua.travel.repository.PlanSpecifications.isPublic;
import static sumdu.edu.ua.travel.repository.PlanSpecifications.ownedBy;
import static sumdu.edu.ua.travel.repository.PlanSpecifications.startsFrom;
import static sumdu.edu.ua.travel.repository.PlanSpecifications.textContains;

@Service
public class PlanService {

    public static final int PAGE_SIZE = 8;

    private static final Logger log = LoggerFactory.getLogger(PlanService.class);

    private final TravelPlanRepository plans;
    private final AppUserRepository users;
    private final Counter createdCounter;

    public PlanService(TravelPlanRepository plans, AppUserRepository users, MeterRegistry meters) {
        this.plans = plans;
        this.users = users;
        this.createdCounter = Counter.builder("planner.plans.created")
                .description("Travel plans created since start")
                .register(meters);
    }

    @Transactional(readOnly = true)
    public Page<TravelPlan> searchPublic(PlanFilter filter, int page) {
        return loaded(plans.findAll(withFilter(isPublic(), filter), pageOf(page, filter)));
    }

    @Transactional(readOnly = true)
    public Page<TravelPlan> searchMine(Actor actor, PlanFilter filter, int page) {
        requireUser(actor);
        return loaded(plans.findAll(withFilter(ownedBy(actor.id()), filter), pageOf(page, filter)));
    }

    @Transactional(readOnly = true)
    public Page<TravelPlan> searchAll(Actor actor, PlanFilter filter, int page) {
        if (!actor.admin()) {
            throw new AccessDeniedException("Усі плани бачить лише адміністратор");
        }
        return loaded(plans.findAll(withFilter(null, filter), pageOf(page, filter)));
    }

    @Transactional(readOnly = true)
    public TravelPlan getForView(UUID id, Actor actor) {
        TravelPlan plan = find(id);
        if (!plan.isPublicPlan() && !canEdit(plan, actor)) {
            throw new NotFoundException("План не знайдено");
        }
        plan.getLocations().size();
        if (plan.getOwner() != null) {
            plan.getOwner().getDisplayName();
        }
        return plan;
    }

    @Transactional(readOnly = true)
    public TravelPlan getForEdit(UUID id, Actor actor) {
        TravelPlan plan = find(id);
        checkCanEdit(plan, actor);
        plan.getLocations().size();
        return plan;
    }

    @Transactional
    public TravelPlan create(Actor actor, PlanData data) {
        requireUser(actor);
        AppUser owner = users.findById(actor.id())
                .orElseThrow(() -> new NotFoundException("Користувача не знайдено"));
        checkRules(data);
        TravelPlan plan = new TravelPlan(owner);
        apply(plan, data);
        TravelPlan saved = plans.save(plan);
        createdCounter.increment();
        log.info("Plan {} '{}' created by {}", saved.getId(), saved.getTitle(), actor.username());
        return saved;
    }

    @Transactional
    public TravelPlan update(UUID id, Actor actor, PlanData data) {
        TravelPlan plan = find(id);
        checkCanEdit(plan, actor);
        checkVersion(plan, data.version());
        checkRules(data);
        apply(plan, data);
        plan.touch();
        log.info("Plan {} updated by {}, version was {}", id, actor.username(), data.version());
        return plan;
    }

    @Transactional
    public void delete(UUID id, Actor actor) {
        TravelPlan plan = find(id);
        checkCanEdit(plan, actor);
        plans.delete(plan);
        log.info("Plan {} '{}' deleted by {}", id, plan.getTitle(), actor.username());
    }

    @Transactional
    public TravelPlan copy(UUID id, Actor actor) {
        requireUser(actor);
        TravelPlan source = getForView(id, actor);
        AppUser owner = users.findById(actor.id())
                .orElseThrow(() -> new NotFoundException("Користувача не знайдено"));
        TravelPlan copy = new TravelPlan(owner);
        String title = source.getTitle() + " (копія)";
        copy.setTitle(title.length() > 200 ? title.substring(0, 200) : title);
        copy.setDescription(source.getDescription());
        copy.setStartDate(source.getStartDate());
        copy.setEndDate(source.getEndDate());
        copy.setBudget(source.getBudget());
        copy.setCurrency(source.getCurrency());
        copy.setPublicPlan(false);
        int order = 1;
        for (Location from : source.getLocations()) {
            Location to = new Location(copy, order++);
            to.setName(from.getName());
            to.setAddress(from.getAddress());
            to.setLatitude(from.getLatitude());
            to.setLongitude(from.getLongitude());
            to.setArrivalDate(from.getArrivalDate());
            to.setDepartureDate(from.getDepartureDate());
            to.setBudget(from.getBudget());
            to.setNotes(from.getNotes());
            copy.getLocations().add(to);
        }
        TravelPlan saved = plans.save(copy);
        createdCounter.increment();
        log.info("Plan {} copied to {} by {}", id, saved.getId(), actor.username());
        return saved;
    }

    public PlanSummary summarize(TravelPlan plan) {
        List<Location> locations = plan.getLocations();
        BigDecimal spent = BigDecimal.ZERO;
        for (Location l : locations) {
            if (l.getBudget() != null) {
                spent = spent.add(l.getBudget());
            }
        }
        BigDecimal budget = plan.getBudget();
        BigDecimal remaining = budget == null ? null : budget.subtract(spent);
        boolean over = remaining != null && remaining.signum() < 0;
        Long days = plan.getDays();
        BigDecimal perDay = budget == null || days == null || days == 0 ? null
                : budget.divide(BigDecimal.valueOf(days), 2, RoundingMode.HALF_UP);

        List<String> warnings = new ArrayList<>();
        if (over) {
            warnings.add("Витрати на локації перевищують бюджет плану на " + remaining.negate() + " " + plan.getCurrency());
        }
        LocalDate start = plan.getStartDate();
        LocalDate end = plan.getEndDate();
        Location previous = null;
        for (Location l : locations) {
            LocalDate arrival = l.getArrivalDate() == null ? null : Zones.toLocal(l.getArrivalDate()).toLocalDate();
            LocalDate departure = l.getDepartureDate() == null ? null : Zones.toLocal(l.getDepartureDate()).toLocalDate();
            if (start != null && arrival != null && arrival.isBefore(start)) {
                warnings.add("«" + l.getName() + "»: прибуття раніше за початок подорожі");
            }
            if (end != null && departure != null && departure.isAfter(end)) {
                warnings.add("«" + l.getName() + "»: виїзд пізніше за кінець подорожі");
            }
            if (previous != null && previous.getDepartureDate() != null && l.getArrivalDate() != null
                    && l.getArrivalDate().isBefore(previous.getDepartureDate())) {
                warnings.add("«" + l.getName() + "»: прибуття раніше, ніж виїзд з «" + previous.getName() + "»");
            }
            previous = l;
        }
        return new PlanSummary(days, locations.size(), budget, spent, remaining, perDay, over, warnings);
    }

    public boolean canEdit(TravelPlan plan, Actor actor) {
        return actor != null && !actor.isGuest() && (actor.admin() || plan.isOwnedBy(actor.id()));
    }

    void checkCanEdit(TravelPlan plan, Actor actor) {
        if (!canEdit(plan, actor)) {
            log.warn("User {} tried to change plan {} without rights", actor == null ? null : actor.username(), plan.getId());
            throw new AccessDeniedException("Це не ваш план");
        }
    }

    TravelPlan find(UUID id) {
        return plans.findById(id).orElseThrow(() -> new NotFoundException("План не знайдено"));
    }

    static void checkVersion(TravelPlan plan, Integer expected) {
        if (expected == null || !expected.equals(plan.getVersion())) {
            throw new VersionConflictException(
                    "Цей план уже змінив хтось інший, поки ви редагували. Перегляньте актуальні дані і внесіть зміни ще раз.",
                    plan.getId());
        }
    }

    static void checkRules(PlanData data) {
        if (data.title() == null || data.title().isBlank()) {
            throw new BusinessRuleException("Назва плану обов'язкова");
        }
        if (data.startDate() != null && data.endDate() != null && data.endDate().isBefore(data.startDate())) {
            throw new BusinessRuleException("Дата завершення не може бути раніше за дату початку");
        }
        if (data.budget() != null && data.budget().signum() < 0) {
            throw new BusinessRuleException("Бюджет не може бути від'ємним");
        }
        if (data.currency() == null || !data.currency().trim().toUpperCase().matches("[A-Z]{3}")) {
            throw new BusinessRuleException("Валюта має бути кодом з трьох літер, наприклад UAH");
        }
    }

    private static void apply(TravelPlan plan, PlanData data) {
        plan.setTitle(data.title().trim());
        plan.setDescription(data.description() == null || data.description().isBlank() ? null : data.description().trim());
        plan.setStartDate(data.startDate());
        plan.setEndDate(data.endDate());
        plan.setBudget(data.budget());
        plan.setCurrency(data.currency().trim().toUpperCase());
        plan.setPublicPlan(data.publicPlan());
    }

    private static Page<TravelPlan> loaded(Page<TravelPlan> page) {
        for (TravelPlan plan : page.getContent()) {
            plan.getLocations().size();
            if (plan.getOwner() != null) {
                plan.getOwner().getDisplayName();
            }
        }
        return page;
    }

    private static void requireUser(Actor actor) {
        if (actor == null || actor.isGuest()) {
            throw new AccessDeniedException("Потрібно увійти");
        }
    }

    private static Specification<TravelPlan> withFilter(Specification<TravelPlan> base, PlanFilter f) {
        Specification<TravelPlan> spec = Specification.where(base);
        if (f == null) {
            return spec;
        }
        return spec.and(textContains(f.q()))
                .and(startsFrom(f.from()))
                .and(endsBefore(f.to()))
                .and(budgetAtMost(f.maxBudget()))
                .and(inCurrency(f.currency()));
    }

    private static PageRequest pageOf(int page, PlanFilter f) {
        String sort = f == null || f.sort() == null ? "new" : f.sort();
        Sort order = switch (sort) {
            case "start" -> Sort.by(Sort.Order.asc("startDate").nullsLast(), Sort.Order.desc("updatedAt"));
            case "budget" -> Sort.by(Sort.Order.asc("budget").nullsLast(), Sort.Order.desc("updatedAt"));
            case "title" -> Sort.by("title");
            default -> Sort.by(Sort.Direction.DESC, "updatedAt");
        };
        return PageRequest.of(Math.max(page, 0), PAGE_SIZE, order);
    }
}
