package sumdu.edu.ua.travel.web.form;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.util.UriComponentsBuilder;
import sumdu.edu.ua.travel.service.PlanFilter;

import java.math.BigDecimal;
import java.time.LocalDate;

public class FilterForm {

    private String q;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate from;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate to;

    private BigDecimal maxBudget;

    private String currency;

    private String sort = "new";

    private int page;

    public PlanFilter toFilter() {
        return new PlanFilter(q, from, to, maxBudget, currency, sort);
    }

    public String urlFor(String path, int targetPage) {
        UriComponentsBuilder b = UriComponentsBuilder.fromPath(path);
        if (q != null && !q.isBlank()) {
            b.queryParam("q", q);
        }
        if (from != null) {
            b.queryParam("from", from);
        }
        if (to != null) {
            b.queryParam("to", to);
        }
        if (maxBudget != null) {
            b.queryParam("maxBudget", maxBudget.toPlainString());
        }
        if (currency != null && !currency.isBlank()) {
            b.queryParam("currency", currency);
        }
        if (sort != null && !"new".equals(sort)) {
            b.queryParam("sort", sort);
        }
        b.queryParam("page", targetPage);
        return b.encode().build().toUriString();
    }

    public boolean isActive() {
        return (q != null && !q.isBlank()) || from != null || to != null || maxBudget != null
                || (currency != null && !currency.isBlank());
    }

    public String getQ() {
        return q;
    }

    public void setQ(String q) {
        this.q = q;
    }

    public LocalDate getFrom() {
        return from;
    }

    public void setFrom(LocalDate from) {
        this.from = from;
    }

    public LocalDate getTo() {
        return to;
    }

    public void setTo(LocalDate to) {
        this.to = to;
    }

    public BigDecimal getMaxBudget() {
        return maxBudget;
    }

    public void setMaxBudget(BigDecimal maxBudget) {
        this.maxBudget = maxBudget;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getSort() {
        return sort;
    }

    public void setSort(String sort) {
        this.sort = sort;
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }
}
