package sumdu.edu.ua.travel.web;

import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import sumdu.edu.ua.travel.domain.TravelPlan;
import sumdu.edu.ua.travel.security.Actors;
import sumdu.edu.ua.travel.service.Actor;
import sumdu.edu.ua.travel.service.BusinessRuleException;
import sumdu.edu.ua.travel.service.PlanService;
import sumdu.edu.ua.travel.web.form.FilterForm;
import sumdu.edu.ua.travel.web.form.PlanForm;

import java.util.UUID;

@Controller
public class PlanController {

    private final PlanService plans;

    public PlanController(PlanService plans) {
        this.plans = plans;
    }

    @GetMapping("/plans/public")
    public String publicPlans(@ModelAttribute("filter") FilterForm filter, BindingResult ignored, Model model) {
        return Listing.show(model, "Публічні подорожі", "/plans/public",
                plans.searchPublic(filter.toFilter(), filter.getPage()), filter);
    }

    @GetMapping("/my/plans")
    public String myPlans(@ModelAttribute("filter") FilterForm filter, BindingResult ignored, Model model,
                          Authentication auth) {
        return Listing.show(model, "Мої подорожі", "/my/plans",
                plans.searchMine(Actors.of(auth), filter.toFilter(), filter.getPage()), filter);
    }

    @GetMapping("/plans/{id}")
    public String view(@PathVariable UUID id, Model model, Authentication auth) {
        Actor actor = Actors.of(auth);
        TravelPlan plan = plans.getForView(id, actor);
        model.addAttribute("plan", plan);
        model.addAttribute("summary", plans.summarize(plan));
        model.addAttribute("canEdit", plans.canEdit(plan, actor));
        model.addAttribute("canCopy", !actor.isGuest() && !plan.isOwnedBy(actor.id()));
        return "plans/view";
    }

    @GetMapping("/plans/new")
    public String newForm(Model model) {
        model.addAttribute("form", new PlanForm());
        model.addAttribute("action", "/plans");
        return "plans/form";
    }

    @PostMapping("/plans")
    public String create(@Valid @ModelAttribute("form") PlanForm form, BindingResult errors, Model model,
                         Authentication auth, RedirectAttributes flash) {
        model.addAttribute("action", "/plans");
        if (errors.hasErrors()) {
            return "plans/form";
        }
        try {
            TravelPlan saved = plans.create(Actors.of(auth), form.toData());
            flash.addFlashAttribute("message", "План створено. Тепер додайте місця, які хочете відвідати.");
            return "redirect:/plans/" + saved.getId();
        } catch (BusinessRuleException e) {
            model.addAttribute("error", e.getMessage());
            return "plans/form";
        }
    }

    @GetMapping("/plans/{id}/edit")
    public String editForm(@PathVariable UUID id, Model model, Authentication auth) {
        TravelPlan plan = plans.getForEdit(id, Actors.of(auth));
        model.addAttribute("form", PlanForm.of(plan));
        model.addAttribute("action", "/plans/" + id);
        model.addAttribute("planId", id);
        return "plans/form";
    }

    @PostMapping("/plans/{id}")
    public String update(@PathVariable UUID id, @Valid @ModelAttribute("form") PlanForm form, BindingResult errors,
                         Model model, Authentication auth, RedirectAttributes flash) {
        model.addAttribute("action", "/plans/" + id);
        model.addAttribute("planId", id);
        if (errors.hasErrors()) {
            return "plans/form";
        }
        try {
            plans.update(id, Actors.of(auth), form.toData());
        } catch (BusinessRuleException e) {
            model.addAttribute("error", e.getMessage());
            return "plans/form";
        }
        flash.addFlashAttribute("message", "Зміни збережено");
        return "redirect:/plans/" + id;
    }

    @PostMapping("/plans/{id}/delete")
    public String delete(@PathVariable UUID id, Authentication auth, RedirectAttributes flash) {
        Actor actor = Actors.of(auth);
        plans.delete(id, actor);
        flash.addFlashAttribute("message", "План видалено");
        return "redirect:/my/plans";
    }

    @PostMapping("/plans/{id}/copy")
    public String copy(@PathVariable UUID id, Authentication auth, RedirectAttributes flash) {
        TravelPlan copy = plans.copy(id, Actors.of(auth));
        flash.addFlashAttribute("message", "План скопійовано до ваших подорожей. Копія поки що приватна.");
        return "redirect:/plans/" + copy.getId();
    }
}
