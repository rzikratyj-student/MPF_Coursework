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
import sumdu.edu.ua.travel.domain.Location;
import sumdu.edu.ua.travel.domain.TravelPlan;
import sumdu.edu.ua.travel.security.Actors;
import sumdu.edu.ua.travel.service.BusinessRuleException;
import sumdu.edu.ua.travel.service.LocationService;
import sumdu.edu.ua.travel.service.PlanService;
import sumdu.edu.ua.travel.web.form.LocationForm;

import java.util.UUID;

@Controller
public class LocationController {

    private final LocationService locations;
    private final PlanService plans;

    public LocationController(LocationService locations, PlanService plans) {
        this.locations = locations;
        this.plans = plans;
    }

    @GetMapping("/plans/{planId}/locations/new")
    public String newForm(@PathVariable UUID planId, Model model, Authentication auth) {
        TravelPlan plan = plans.getForEdit(planId, Actors.of(auth));
        model.addAttribute("form", new LocationForm());
        fill(model, plan.getId(), plan.getTitle(), "/plans/" + planId + "/locations");
        return "locations/form";
    }

    @PostMapping("/plans/{planId}/locations")
    public String add(@PathVariable UUID planId, @Valid @ModelAttribute("form") LocationForm form,
                      BindingResult errors, Model model, Authentication auth, RedirectAttributes flash) {
        if (errors.hasErrors()) {
            TravelPlan plan = plans.getForEdit(planId, Actors.of(auth));
            fill(model, planId, plan.getTitle(), "/plans/" + planId + "/locations");
            return "locations/form";
        }
        try {
            Location saved = locations.add(planId, Actors.of(auth), form.toData());
            flash.addFlashAttribute("message", "Додано «" + saved.getName() + "»");
        } catch (BusinessRuleException e) {
            TravelPlan plan = plans.getForEdit(planId, Actors.of(auth));
            fill(model, planId, plan.getTitle(), "/plans/" + planId + "/locations");
            model.addAttribute("error", e.getMessage());
            return "locations/form";
        }
        return "redirect:/plans/" + planId;
    }

    @GetMapping("/locations/{id}/edit")
    public String editForm(@PathVariable UUID id, Model model, Authentication auth) {
        Location location = locations.getForEdit(id, Actors.of(auth));
        model.addAttribute("form", LocationForm.of(location));
        fill(model, location.getPlan().getId(), location.getPlan().getTitle(), "/locations/" + id);
        return "locations/form";
    }

    @PostMapping("/locations/{id}")
    public String update(@PathVariable UUID id, @Valid @ModelAttribute("form") LocationForm form,
                         BindingResult errors, Model model, Authentication auth, RedirectAttributes flash) {
        if (errors.hasErrors()) {
            Location location = locations.getForEdit(id, Actors.of(auth));
            fill(model, location.getPlan().getId(), location.getPlan().getTitle(), "/locations/" + id);
            return "locations/form";
        }
        try {
            Location saved = locations.update(id, Actors.of(auth), form.toData());
            flash.addFlashAttribute("message", "Зміни збережено");
            return "redirect:/plans/" + saved.getPlan().getId();
        } catch (BusinessRuleException e) {
            Location location = locations.getForEdit(id, Actors.of(auth));
            fill(model, location.getPlan().getId(), location.getPlan().getTitle(), "/locations/" + id);
            model.addAttribute("error", e.getMessage());
            return "locations/form";
        }
    }

    @PostMapping("/locations/{id}/delete")
    public String delete(@PathVariable UUID id, Authentication auth, RedirectAttributes flash) {
        UUID planId = locations.delete(id, Actors.of(auth));
        flash.addFlashAttribute("message", "Місце видалено з маршруту");
        return "redirect:/plans/" + planId;
    }

    @PostMapping("/locations/{id}/up")
    public String up(@PathVariable UUID id, Authentication auth) {
        return "redirect:/plans/" + locations.move(id, Actors.of(auth), true);
    }

    @PostMapping("/locations/{id}/down")
    public String down(@PathVariable UUID id, Authentication auth) {
        return "redirect:/plans/" + locations.move(id, Actors.of(auth), false);
    }

    private static void fill(Model model, UUID planId, String planTitle, String action) {
        model.addAttribute("planId", planId);
        model.addAttribute("planTitle", planTitle);
        model.addAttribute("action", action);
    }
}
