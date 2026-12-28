package de.campusflow.fachlogik.buchungskern;

import java.time.Instant;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BuchungsregelnTest {

    private static final Instant JETZT =
            Instant.parse("2026-12-28T10:00:00Z");

    private static final Instant VON =
            JETZT.plusSeconds(7200);

    @Test
    void buchungUnter30MinutenAblehnen() {
        assertThrows(IllegalArgumentException.class,
                () -> Buchungsregeln.pruefen(
                        VON, VON.plusSeconds(1740), JETZT));
    }

    @Test
    void buchungGenau30MinutenErlauben() {
        assertDoesNotThrow(() -> Buchungsregeln.pruefen(
                VON, VON.plusSeconds(1800), JETZT));
    }

    @Test
    void buchungUeber30MinutenErlauben() {
        assertDoesNotThrow(() -> Buchungsregeln.pruefen(
                VON, VON.plusSeconds(1860), JETZT));
    }

    @Test
    void vorlaufUnterEinerStundeAblehnen() {
        Instant von = JETZT.plusSeconds(3540);

        assertThrows(IllegalArgumentException.class,
                () -> Buchungsregeln.pruefen(
                        von, von.plusSeconds(3600), JETZT));
    }

    @Test
    void vorlaufGenauEineStundeErlauben() {
        Instant von = JETZT.plusSeconds(3600);

        assertDoesNotThrow(() -> Buchungsregeln.pruefen(
                von, von.plusSeconds(3600), JETZT));
    }

    @Test
    void vorlaufUeberEineStundeErlauben() {
        Instant von = JETZT.plusSeconds(3660);

        assertDoesNotThrow(() -> Buchungsregeln.pruefen(
                von, von.plusSeconds(3600), JETZT));
    }

    @Test
    void buchungUnterSechsMonatenErlauben() {
        Instant von = Instant.parse("2027-06-27T09:00:00Z");

        assertDoesNotThrow(() -> Buchungsregeln.pruefen(
                von, von.plusSeconds(3600), JETZT));
    }

    @Test
    void buchungGenauSechsMonateErlauben() {
        Instant von = Instant.parse("2027-06-28T09:00:00Z");

        assertDoesNotThrow(() -> Buchungsregeln.pruefen(
                von, von.plusSeconds(3600), JETZT));
    }

    @Test
    void buchungUeberSechsMonateAblehnen() {
        Instant von = Instant.parse("2027-06-28T09:01:00Z");

        assertThrows(IllegalArgumentException.class,
                () -> Buchungsregeln.pruefen(
                        von, von.plusSeconds(3600), JETZT));
    }
}
