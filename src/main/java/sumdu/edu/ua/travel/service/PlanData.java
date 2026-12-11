package sumdu.edu.ua.travel.service;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PlanData(String title, String description, LocalDate startDate, LocalDate endDate,
                       BigDecimal budget, String currency, boolean publicPlan, Integer version) {
}
