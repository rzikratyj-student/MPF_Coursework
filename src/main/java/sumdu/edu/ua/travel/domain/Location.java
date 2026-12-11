package sumdu.edu.ua.travel.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.UUID;

@Entity
@Table(name = "locations")
public class Location {

    private static final ZoneId KYIV = ZoneId.of("Europe/Kyiv");

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "travel_plan_id")
    private TravelPlan plan;

    @Column(nullable = false, length = 200)
    private String name;

    private String address;

    @Column(precision = 10, scale = 6)
    private BigDecimal latitude;

    @Column(precision = 11, scale = 6)
    private BigDecimal longitude;

    @Column(name = "visit_order")
    private Integer visitOrder;

    @Column(name = "arrival_date")
    private OffsetDateTime arrivalDate;

    @Column(name = "departure_date")
    private OffsetDateTime departureDate;

    @Column(precision = 10, scale = 2)
    private BigDecimal budget;

    private String notes;

    @Column(name = "created_at", updatable = false)
    private OffsetDateTime createdAt;

    @Version
    private Integer version = 1;

    protected Location() {
    }

    public Location(TravelPlan plan, int visitOrder) {
        this.plan = plan;
        this.visitOrder = visitOrder;
    }

    @PrePersist
    void beforeInsert() {
        createdAt = OffsetDateTime.now();
    }

    public LocalDateTime getArrivalLocal() {
        return arrivalDate == null ? null : arrivalDate.atZoneSameInstant(KYIV).toLocalDateTime();
    }

    public LocalDateTime getDepartureLocal() {
        return departureDate == null ? null : departureDate.atZoneSameInstant(KYIV).toLocalDateTime();
    }

    public boolean hasCoordinates() {
        return latitude != null && longitude != null;
    }

    public UUID getId() {
        return id;
    }

    public TravelPlan getPlan() {
        return plan;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public BigDecimal getLatitude() {
        return latitude;
    }

    public void setLatitude(BigDecimal latitude) {
        this.latitude = latitude;
    }

    public BigDecimal getLongitude() {
        return longitude;
    }

    public void setLongitude(BigDecimal longitude) {
        this.longitude = longitude;
    }

    public Integer getVisitOrder() {
        return visitOrder;
    }

    public void setVisitOrder(Integer visitOrder) {
        this.visitOrder = visitOrder;
    }

    public OffsetDateTime getArrivalDate() {
        return arrivalDate;
    }

    public void setArrivalDate(OffsetDateTime arrivalDate) {
        this.arrivalDate = arrivalDate;
    }

    public OffsetDateTime getDepartureDate() {
        return departureDate;
    }

    public void setDepartureDate(OffsetDateTime departureDate) {
        this.departureDate = departureDate;
    }

    public BigDecimal getBudget() {
        return budget;
    }

    public void setBudget(BigDecimal budget) {
        this.budget = budget;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public Integer getVersion() {
        return version;
    }
}
