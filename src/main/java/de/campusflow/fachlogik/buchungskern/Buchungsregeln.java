package de.campusflow.fachlogik.buchungskern;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;

/** SP-109: Fachliche Zeitregeln fuer Buchungen. */
public final class Buchungsregeln {

    private static final Duration MINDESTDAUER = Duration.ofMinutes(30);
    private static final Duration MINDESTVORLAUF = Duration.ofHours(1);
    private static final ZoneId ZEITZONE = ZoneId.of("Europe/Berlin");

    private Buchungsregeln() {
    }

    public static void pruefen(Instant von, Instant bis, Instant jetzt) {

        if (von == null || bis == null || !von.isBefore(bis)) {
            throw new IllegalArgumentException("Zeitraum ungueltig");
        }

        if (Duration.between(von, bis).compareTo(MINDESTDAUER) < 0) {
            throw new IllegalArgumentException(
                    "Die Mindestbuchungsdauer betraegt 30 Minuten");
        }

        if (von.isBefore(jetzt.plus(MINDESTVORLAUF))) {
            throw new IllegalArgumentException(
                    "Die Mindestvorlaufzeit betraegt eine Stunde");
        }

        Instant buchungshorizont = jetzt.atZone(ZEITZONE)
                .plusMonths(6).toInstant();

        if (von.isAfter(buchungshorizont)) {
            throw new IllegalArgumentException(
                    "Buchungen sind maximal sechs Monate im Voraus moeglich");
        }
    }
}
