package sumdu.edu.ua.travel.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record LocationData(String name, String address, BigDecimal latitude, BigDecimal longitude,
                           LocalDateTime arrival, LocalDateTime departure, BigDecimal budget,
                           String notes, Integer version) {
}
