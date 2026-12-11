package sumdu.edu.ua.travel.service;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;

public final class Zones {

    public static final ZoneId KYIV = ZoneId.of("Europe/Kyiv");

    private Zones() {
    }

    public static OffsetDateTime toOffset(LocalDateTime value) {
        return value == null ? null : value.atZone(KYIV).toOffsetDateTime();
    }

    public static LocalDateTime toLocal(OffsetDateTime value) {
        return value == null ? null : value.atZoneSameInstant(KYIV).toLocalDateTime();
    }
}
