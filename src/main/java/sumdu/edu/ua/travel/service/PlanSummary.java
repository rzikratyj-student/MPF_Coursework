package sumdu.edu.ua.travel.service;

import java.math.BigDecimal;
import java.util.List;

public record PlanSummary(Long days, int locations, BigDecimal planBudget, BigDecimal locationsBudget,
                          BigDecimal remaining, BigDecimal perDay, boolean overBudget, List<String> warnings) {
}
