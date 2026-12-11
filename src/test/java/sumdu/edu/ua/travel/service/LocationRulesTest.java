package sumdu.edu.ua.travel.service;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LocationRulesTest {

    private static LocationData data(String name, String lat, String lon, LocalDateTime in, LocalDateTime out, String budget) {
        return new LocationData(name, null, lat == null ? null : new BigDecimal(lat), lon == null ? null : new BigDecimal(lon),
                in, out, budget == null ? null : new BigDecimal(budget), null, null);
    }

    @Test
    void goodLocationPasses() {
        assertDoesNotThrow(() -> LocationService.checkRules(
                data("Яремче", "48.45", "24.55", LocalDateTime.of(2027, 1, 15, 10, 0), LocalDateTime.of(2027, 1, 16, 9, 0), "100")));
    }

    @Test
    void emptyNameIsRejected() {
        assertThrows(BusinessRuleException.class, () -> LocationService.checkRules(data(" ", null, null, null, null, null)));
    }

    @Test
    void onlyOneCoordinateIsRejected() {
        assertThrows(BusinessRuleException.class, () -> LocationService.checkRules(data("Львів", "49.8", null, null, null, null)));
    }

    @Test
    void departureBeforeArrivalIsRejected() {
        assertThrows(BusinessRuleException.class, () -> LocationService.checkRules(
                data("Львів", null, null, LocalDateTime.of(2027, 3, 21, 10, 0), LocalDateTime.of(2027, 3, 20, 10, 0), null)));
    }

    @Test
    void negativeBudgetIsRejected() {
        assertThrows(BusinessRuleException.class, () -> LocationService.checkRules(data("Львів", null, null, null, null, "-1")));
    }
}
