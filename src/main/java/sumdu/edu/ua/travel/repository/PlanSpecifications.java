package sumdu.edu.ua.travel.repository;

import org.springframework.data.jpa.domain.Specification;
import sumdu.edu.ua.travel.domain.TravelPlan;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class PlanSpecifications {

    private PlanSpecifications() {
    }

    public static Specification<TravelPlan> isPublic() {
        return (root, query, cb) -> cb.isTrue(root.get("publicPlan"));
    }

    public static Specification<TravelPlan> ownedBy(Long userId) {
        return (root, query, cb) -> cb.equal(root.get("owner").get("id"), userId);
    }

    public static Specification<TravelPlan> textContains(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        String like = "%" + text.trim().toLowerCase() + "%";
        return (root, query, cb) -> cb.or(
                cb.like(cb.lower(root.get("title")), like),
                cb.like(cb.lower(cb.coalesce(root.get("description"), "")), like));
    }

    public static Specification<TravelPlan> startsFrom(LocalDate from) {
        if (from == null) {
            return null;
        }
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("startDate"), from);
    }

    public static Specification<TravelPlan> endsBefore(LocalDate to) {
        if (to == null) {
            return null;
        }
        return (root, query, cb) -> cb.lessThanOrEqualTo(root.get("endDate"), to);
    }

    public static Specification<TravelPlan> budgetAtMost(BigDecimal max) {
        if (max == null) {
            return null;
        }
        return (root, query, cb) -> cb.lessThanOrEqualTo(root.get("budget"), max);
    }

    public static Specification<TravelPlan> inCurrency(String currency) {
        if (currency == null || currency.isBlank()) {
            return null;
        }
        return (root, query, cb) -> cb.equal(root.get("currency"), currency.trim().toUpperCase());
    }
}
