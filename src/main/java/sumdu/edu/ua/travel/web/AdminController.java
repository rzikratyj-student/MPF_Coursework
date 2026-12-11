package sumdu.edu.ua.travel.web;

import org.springframework.boot.actuate.health.HealthEndpoint;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import sumdu.edu.ua.travel.config.PlannerInfo;
import sumdu.edu.ua.travel.domain.Role;
import sumdu.edu.ua.travel.security.Actors;
import sumdu.edu.ua.travel.service.BusinessRuleException;
import sumdu.edu.ua.travel.service.PlanService;
import sumdu.edu.ua.travel.service.UserService;
import sumdu.edu.ua.travel.web.form.FilterForm;

import java.util.Map;

@Controller
public class AdminController {

    private final PlanService plans;
    private final UserService users;
    private final PlannerInfo info;
    private final HealthEndpoint health;

    public AdminController(PlanService plans, UserService users, PlannerInfo info, HealthEndpoint health) {
        this.plans = plans;
        this.users = users;
        this.info = info;
        this.health = health;
    }

    @GetMapping("/admin")
    public String dashboard(Model model) {
        model.addAttribute("stats", info.stats());
        model.addAttribute("health", health.health().getStatus().getCode());
        return "admin/dashboard";
    }

    @GetMapping("/admin/plans")
    public String allPlans(@ModelAttribute("filter") FilterForm filter, BindingResult ignored, Model model,
                           Authentication auth) {
        return Listing.show(model, "Усі плани (адміністратор)", "/admin/plans",
                plans.searchAll(Actors.of(auth), filter.toFilter(), filter.getPage()), filter);
    }

    @GetMapping("/admin/users")
    public String users(Model model, Authentication auth) {
        model.addAttribute("users", users.all());
        Map<Long, Long> counts = users.planCounts();
        model.addAttribute("counts", counts);
        model.addAttribute("me", Actors.of(auth).id());
        return "admin/users";
    }

    @PostMapping("/admin/users/{id}/role")
    public String role(@PathVariable long id, @RequestParam Role role, Authentication auth, RedirectAttributes flash) {
        try {
            users.changeRole(id, role, Actors.of(auth));
            flash.addFlashAttribute("message", "Роль змінено");
        } catch (BusinessRuleException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/admin/users/{id}/enabled")
    public String enabled(@PathVariable long id, @RequestParam boolean enabled, Authentication auth,
                          RedirectAttributes flash) {
        try {
            users.setEnabled(id, enabled, Actors.of(auth));
            flash.addFlashAttribute("message", enabled ? "Користувача розблоковано" : "Користувача заблоковано");
        } catch (BusinessRuleException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/users";
    }
}
