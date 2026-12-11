package sumdu.edu.ua.travel.web;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import sumdu.edu.ua.travel.security.Actors;
import sumdu.edu.ua.travel.service.BusinessRuleException;
import sumdu.edu.ua.travel.service.PlanFilter;
import sumdu.edu.ua.travel.service.PlanService;
import sumdu.edu.ua.travel.service.UserService;
import sumdu.edu.ua.travel.web.form.RegisterForm;

@Controller
public class HomeController {

    private final PlanService plans;
    private final UserService users;

    public HomeController(PlanService plans, UserService users) {
        this.plans = plans;
        this.users = users;
    }

    @GetMapping("/")
    public String home(Model model, Authentication auth) {
        model.addAttribute("latest", plans.searchPublic(PlanFilter.empty(), 0).getContent().stream().limit(4).toList());
        model.addAttribute("guest", Actors.of(auth).isGuest());
        return "home";
    }

    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("form", new RegisterForm());
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@ModelAttribute("form") RegisterForm form, Model model, RedirectAttributes flash) {
        try {
            users.register(form.getUsername(), form.getFullName(), form.getPassword(), form.getRepeat());
        } catch (BusinessRuleException e) {
            model.addAttribute("error", e.getMessage());
            return "auth/register";
        }
        flash.addFlashAttribute("message", "Акаунт створено, тепер увійдіть");
        return "redirect:/login";
    }

    @RequestMapping("/403")
    public String forbidden() {
        return "error/403";
    }
}
