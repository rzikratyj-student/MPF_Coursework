package sumdu.edu.ua.travel.web;

import org.springframework.data.domain.Page;
import org.springframework.ui.Model;
import sumdu.edu.ua.travel.domain.TravelPlan;
import sumdu.edu.ua.travel.web.form.FilterForm;

final class Listing {

    private Listing() {
    }

    static String show(Model model, String heading, String path, Page<TravelPlan> page, FilterForm filter) {
        model.addAttribute("heading", heading);
        model.addAttribute("path", path);
        model.addAttribute("plans", page.getContent());
        model.addAttribute("page", page);
        model.addAttribute("filter", filter);
        if (page.hasPrevious()) {
            model.addAttribute("prevUrl", filter.urlFor(path, page.getNumber() - 1));
        }
        if (page.hasNext()) {
            model.addAttribute("nextUrl", filter.urlFor(path, page.getNumber() + 1));
        }
        return "plans/list";
    }
}
