package sumdu.edu.ua.travel.web.form;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;
import sumdu.edu.ua.travel.domain.Location;
import sumdu.edu.ua.travel.service.LocationData;
import sumdu.edu.ua.travel.service.Zones;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class LocationForm {

    @NotBlank(message = "Вкажіть назву місця")
    @Size(max = 200, message = "Назва не довша за 200 символів")
    private String name;

    @Size(max = 500, message = "Адреса не довша за 500 символів")
    private String address;

    @DecimalMin(value = "-90", message = "Широта від -90 до 90")
    @DecimalMax(value = "90", message = "Широта від -90 до 90")
    @Digits(integer = 2, fraction = 6, message = "Не більше 6 знаків після коми")
    private BigDecimal latitude;

    @DecimalMin(value = "-180", message = "Довгота від -180 до 180")
    @DecimalMax(value = "180", message = "Довгота від -180 до 180")
    @Digits(integer = 3, fraction = 6, message = "Не більше 6 знаків після коми")
    private BigDecimal longitude;

    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime arrival;

    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime departure;

    @DecimalMin(value = "0", message = "Бюджет не може бути від'ємним")
    @Digits(integer = 8, fraction = 2, message = "Не більше 8 цифр до коми і 2 після")
    private BigDecimal budget;

    @Size(max = 2000, message = "Нотатки не довші за 2000 символів")
    private String notes;

    private Integer version;

    public static LocationForm of(Location l) {
        LocationForm f = new LocationForm();
        f.name = l.getName();
        f.address = l.getAddress();
        f.latitude = l.getLatitude();
        f.longitude = l.getLongitude();
        f.arrival = Zones.toLocal(l.getArrivalDate());
        f.departure = Zones.toLocal(l.getDepartureDate());
        f.budget = l.getBudget();
        f.notes = l.getNotes();
        f.version = l.getVersion();
        return f;
    }

    public LocationData toData() {
        return new LocationData(name, address, latitude, longitude, arrival, departure, budget, notes, version);
    }

    @AssertTrue(message = "Виїзд не може бути раніше за прибуття")
    public boolean isDatesInOrder() {
        return arrival == null || departure == null || !departure.isBefore(arrival);
    }

    @AssertTrue(message = "Вкажіть і широту, і довготу, або залиште обидва поля порожніми")
    public boolean isCoordinatesComplete() {
        return (latitude == null) == (longitude == null);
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

    public LocalDateTime getArrival() {
        return arrival;
    }

    public void setArrival(LocalDateTime arrival) {
        this.arrival = arrival;
    }

    public LocalDateTime getDeparture() {
        return departure;
    }

    public void setDeparture(LocalDateTime departure) {
        this.departure = departure;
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

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }
}
