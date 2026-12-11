package sumdu.edu.ua.travel.config;

import org.springframework.boot.actuate.info.Info;
import org.springframework.boot.actuate.info.InfoContributor;
import org.springframework.stereotype.Component;
import sumdu.edu.ua.travel.domain.Role;
import sumdu.edu.ua.travel.repository.AppUserRepository;
import sumdu.edu.ua.travel.repository.LocationRepository;
import sumdu.edu.ua.travel.repository.TravelPlanRepository;

import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class PlannerInfo implements InfoContributor {

    private final TravelPlanRepository plans;
    private final LocationRepository locations;
    private final AppUserRepository users;

    public PlannerInfo(TravelPlanRepository plans, LocationRepository locations, AppUserRepository users) {
        this.plans = plans;
        this.locations = locations;
        this.users = users;
    }

    @Override
    public void contribute(Info.Builder builder) {
        builder.withDetail("planner", stats());
    }

    public Map<String, Object> stats() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("plans", plans.count());
        data.put("publicPlans", plans.countByPublicPlanTrue());
        data.put("locations", locations.count());
        data.put("users", users.count());
        data.put("admins", users.countByRole(Role.ADMIN));
        return data;
    }
}
