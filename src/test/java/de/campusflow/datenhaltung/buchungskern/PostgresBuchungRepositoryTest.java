package de.campusflow.datenhaltung.buchungskern;

import de.campusflow.fachlogik.buchungskern.Buchung;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PostgresBuchungRepositoryTest {

    private JpaBuchungRepository jpaRepository;
    private PostgresBuchungRepository repository;

    @BeforeEach
    void setUp() {
        jpaRepository = mock(JpaBuchungRepository.class);
        repository = new PostgresBuchungRepository(jpaRepository);
    }

    @Test
    void speichernDelegiertAnJpaRepository() {
        Buchung buchung = new Buchung("b-1", "r-1", "n-1",
                Instant.parse("2026-01-01T10:00:00Z"),
                Instant.parse("2026-01-01T11:00:00Z"),
                "Vorlesung");

        repository.speichern(buchung);

        verify(jpaRepository).save(buchung);
    }

    @Test
    void findeNachIdDelegiertAnJpaRepository() {
        Buchung buchung = new Buchung("b-1", "r-1", "n-1",
                Instant.parse("2026-01-01T10:00:00Z"),
                Instant.parse("2026-01-01T11:00:00Z"),
                "Vorlesung");
        when(jpaRepository.findById("b-1")).thenReturn(Optional.of(buchung));

        Optional<Buchung> gefunden = repository.findeNachId("b-1");

        assertSame(buchung, gefunden.orElseThrow());
    }

    @Test
    void findeUeberlappendeBeruecksichtigtRaumStatusUndAusnahme() {
        Instant von = Instant.parse("2026-01-01T10:00:00Z");
        Instant bis = von.plus(1, ChronoUnit.HOURS);
        Buchung ueberlappung = new Buchung("b-1", "r-1", "n-1", von.minusSeconds(30), bis.plusSeconds(30), "A");
        Buchung andereRaum = new Buchung("b-2", "r-2", "n-1", von, bis, "B");
        Buchung eigeneBuchung = new Buchung("b-3", "r-1", "n-1", von, bis, "C");
        when(jpaRepository.findAll()).thenReturn(List.of(ueberlappung, andereRaum, eigeneBuchung));

        List<Buchung> gefunden = repository.findeUeberlappende("r-1", von, bis, "b-3");

        assertEquals(List.of(ueberlappung), gefunden);
    }
}
