package sumdu.edu.ua.travel.web.form;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;
import sumdu.edu.ua.travel.domain.TravelPlan;
import sumdu.edu.ua.travel.service.PlanData;

import java.math.BigDecimal;
import java.time.LocalDate;

public class PlanForm {

    @NotBlank(message = "Вкажіть назву")
    @Size(max = 200, message = "Назва не довша за 200 символів")
    private String title;

    @Size(max = 2000, message = "Опис не довший за 2000 символів")
    private String description;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startDate;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate endDate;

    @DecimalMin(value = "0", message = "Бюджет не може бути від'ємним")
    @Digits(integer = 8, fraction = 2, message = "Не більше 8 цифр до коми і 2 після")
    private BigDecimal budget;

    @NotBlank(message = "Вкажіть валюту")
    @Pattern(regexp = "[A-Za-z]{3}", message = "Код валюти з трьох латинських літер, наприклад UAH")
    private String currency = "UAH";

    private boolean publicPlan;

    private Integer version;

    public static PlanForm of(TravelPlan plan) {
        PlanForm f = new PlanForm();
        f.title = plan.getTitle();
        f.description = plan.getDescription();
        f.startDate = plan.getStartDate();
        f.endDate = plan.getEndDate();
        f.budget = plan.getBudget();
        f.currency = plan.getCurrency();
        f.publicPlan = plan.isPublicPlan();
        f.version = plan.getVersion();
        return f;
    }

    public PlanData toData() {
        return new PlanData(title, description, startDate, endDate, budget, currency, publicPlan, version);
    }

    @AssertTrue(message = "Дата завершення не може бути раніше за дату початку")
    public boolean isDatesInOrder() {
        return startDate == null || endDate == null || !endDate.isBefore(startDate);
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public BigDecimal getBudget() {
        return budget;
    }

    public void setBudget(BigDecimal budget) {
        this.budget = budget;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public boolean isPublicPlan() {
        return publicPlan;
    }

    public void setPublicPlan(boolean publicPlan) {
        this.publicPlan = publicPlan;
    }

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }
}
