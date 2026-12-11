package sumdu.edu.ua.travel.service;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PlanFilter(String q, LocalDate from, LocalDate to, BigDecimal maxBudget, String currency, String sort) {

    public static PlanFilter empty() {
        return new PlanFilter(null, null, null, null, null, null);
    }
}
