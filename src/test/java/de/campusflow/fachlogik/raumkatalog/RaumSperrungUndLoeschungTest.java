package de.campusflow.fachlogik.raumkatalog;

import de.campusflow.datenhaltung.buchungskern.BestaetigungsVersender;
import de.campusflow.datenhaltung.buchungskern.InMemoryBuchungRepository;
import de.campusflow.datenhaltung.raumkatalog.FacilityAdapter;
import de.campusflow.datenhaltung.raumkatalog.InMemoryRaumRepository;
import de.campusflow.fachlogik.buchungskern.Buchung;
import de.campusflow.fachlogik.buchungskern.BuchungAenderung;
import de.campusflow.fachlogik.buchungskern.BuchungDaten;
import de.campusflow.fachlogik.buchungskern.BuchungService;
import de.campusflow.fachlogik.buchungskern.BuchungStatus;
import de.campusflow.fachlogik.gemeinsam.BerechtigungsFehler;
import de.campusflow.fachlogik.gemeinsam.KonfliktFehler;
import de.campusflow.fachlogik.zugangskontrolle.BerechtigungsPruefer;
import de.campusflow.fachlogik.zugangskontrolle.Nutzer;
import de.campusflow.fachlogik.zugangskontrolle.Rolle;
import de.campusflow.fachlogik.zugangskontrolle.RollenBasierterBerechtigungsPruefer;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

import static org.junit.jupiter.api.Assertions.*;

class RaumSperrungUndLoeschungTest {

    private InMemoryRaumRepository raumRepo;
    private InMemoryBuchungRepository buchungRepo;
    private RaumKatalogService raumKatalogService;
    private BuchungService buchungService;
    private Nutzer admin;
    private Nutzer student;

    @BeforeEach
    void setUp() {
        raumRepo = new InMemoryRaumRepository();
        buchungRepo = new InMemoryBuchungRepository();
        BerechtigungsPruefer pruefer = new RollenBasierterBerechtigungsPruefer();
        BestaetigungsVersender versender = buchung -> {}; // Mock/No-op Versender

        buchungService = new BuchungService(buchungRepo, raumRepo, versender, pruefer);

        // EventPublisher leitet Events direkt an den buchungService weiter
        ApplicationEventPublisher eventPublisher = event -> {
            if (event instanceof RaumGesperrtEvent rge) {
                buchungService.onRaumGesperrt(rge);
            } else if (event instanceof RaumGeloeschtEvent rle) {
                buchungService.onRaumGeloescht(rle);
            }
        };

        FacilityAdapter facilityAdapter = new FacilityAdapter() {
            @Override public void raumErstellt(Raum raum) {}
            @Override public void raumAktualisiert(Raum raum) {}
            @Override public void raumGesperrt(Raum raum) {}
        };

        raumKatalogService = new RaumKatalogService(raumRepo, facilityAdapter, pruefer, eventPublisher, buchungRepo);

        admin = new Nutzer("n-admin", "admin01", "Admin Lukas", Set.of(Rolle.ADMIN));
        student = new Nutzer("n-stud", "stud01", "Student Anna", Set.of(Rolle.STUDENT));
    }

    @Test
    @DisplayName("EC-10: Raum sperren storniert automatisch bestehende Buchungen im Zeitraum")
    void raumSperren_storniertUeberlappendeBuchungenAutomatisch() {
        // 1. Raum anlegen
        Raum raum = raumKatalogService.raumAnlegen(
                new RaumDaten("Seminarraum A1", 30, List.of("Beamer"), "Seminarraum", null), admin);

        // 2. Buchung anlegen
        Instant start = Instant.now().plus(2, ChronoUnit.HOURS);
        Instant ende = Instant.now().plus(4, ChronoUnit.HOURS);
        Buchung buchung = buchungService.buchungAnlegen(
                new BuchungDaten(raum.getId(), start, ende, "Mathe Tutorium"), student);

        assertEquals(BuchungStatus.GEPLANT, buchung.getStatus());

        // 3. Admin sperrt den Raum ohne Angabe von Name/Daten
        raumKatalogService.raumSperren(raum.getId(), start.minus(1, ChronoUnit.HOURS), ende.plus(1, ChronoUnit.HOURS), admin);

        // 4. Raum ist gesperrt
        Raum gesperrterRaum = raumKatalogService.getRaum(raum.getId());
        assertEquals(RaumStatus.GESPERRT, gesperrterRaum.getStatus());

        // 5. Buchung wurde automatisch storniert!
        Buchung aktualisierteBuchung = buchungService.getBuchung(buchung.getId());
        assertEquals(BuchungStatus.STORNIERT, aktualisierteBuchung.getStatus());
    }

    @Test
    @DisplayName("SP-92: ADMIN darf Raum mit aktiven Buchungen nicht loeschen")
    void raumLoeschenMitAktivenBuchungenAbgelehnt() {
        Raum raum = raumKatalogService.raumAnlegen(
                new RaumDaten("TEST-SP27", 20, List.of(),
                        "Seminarraum", null), admin);

        Instant start = Instant.now().plus(1, ChronoUnit.DAYS);
        Instant ende = start.plus(1, ChronoUnit.HOURS);

        Buchung buchung = buchungService.buchungAnlegen(
                new BuchungDaten(raum.getId(), start, ende,
                        "SP-27"), student);

        assertThrows(BerechtigungsFehler.class, () ->
                raumKatalogService.raumLoeschen(raum.getId(), admin));

        assertTrue(raumRepo.findeNachId(raum.getId()).isPresent());
        Buchung erhalten = buchungService.getBuchung(buchung.getId());
        assertEquals(BuchungStatus.GEPLANT, erhalten.getStatus());
        assertEquals(start, erhalten.getVon());
        assertEquals(ende, erhalten.getBis());
        assertEquals("SP-27", erhalten.getZweck());
    }

    @Test
    @DisplayName("SP-92: ADMIN darf Raum mit stornierten Buchungen nicht loeschen")
    void raumNachSperrungNichtLoeschbar() {
        Raum raum = raumKatalogService.raumAnlegen(
                new RaumDaten("TEST-SP27", 20, List.of(),
                        "Seminarraum", null), admin);

        Instant start = Instant.now().plus(1, ChronoUnit.DAYS);
        Instant ende = start.plus(1, ChronoUnit.HOURS);

        Buchung buchung = buchungService.buchungAnlegen(
                new BuchungDaten(raum.getId(), start, ende,
                        "SP-27"), student);

        raumKatalogService.raumSperren(
                raum.getId(), start, ende, admin);

        assertEquals(BuchungStatus.STORNIERT,
                buchungService.getBuchung(buchung.getId()).getStatus());

        assertThrows(BerechtigungsFehler.class, () ->
                raumKatalogService.raumLoeschen(raum.getId(), admin));

        assertTrue(raumRepo.findeNachId(raum.getId()).isPresent());
        assertEquals(BuchungStatus.STORNIERT,
                buchungService.getBuchung(buchung.getId()).getStatus());
    }

    @Test
    @DisplayName("SP-92: ADMIN darf Raum ohne Buchungen nicht loeschen")
    void raumOhneBuchungenNichtLoeschbar() {
        Raum raum = raumKatalogService.raumAnlegen(
                new RaumDaten("TEST-SP27", 20, List.of(),
                        "Seminarraum", null), admin);

        assertThrows(BerechtigungsFehler.class, () ->
                raumKatalogService.raumLoeschen(raum.getId(), admin));

        assertTrue(raumRepo.findeNachId(raum.getId()).isPresent());
    }

    @Test
    @DisplayName("Negativfall (403): Student darf keinen Raum sperren")
    void studentDarfKeinenRaumSperren() {
        Raum raum = raumKatalogService.raumAnlegen(
                new RaumDaten("Seminarraum C3", 25, List.of(), "Seminarraum", null), admin);

        assertThrows(BerechtigungsFehler.class, () ->
                raumKatalogService.raumSperren(raum.getId(), Instant.now(), Instant.now().plus(1, ChronoUnit.HOURS), student));
    }

    @Test
    @DisplayName("Negativfall (422): Raumgröße zu -5 ändern wirft Invarianten-Fehler")
    void raumAktualisieren_wirftFehler_wennKapazitaetUngueltig() {
        Raum raum = raumKatalogService.raumAnlegen(
                new RaumDaten("Seminarraum D4", 40, List.of(), "Seminarraum", null), admin);

        // Versuch, die Raumgröße auf -5 zu ändern
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                raumKatalogService.raumAktualisieren(
                        raum.getId(),
                        new RaumDaten(null, -5, null, null, null),
                        admin));

        assertTrue(ex.getMessage().contains("Kapazitaet muss mindestens 1 sein") || ex.getMessage().contains("-5"));
    }

    @Test
    @DisplayName("SP-24: A101 kann mehrere Sperrzeitraeume haben")
    void mehrereSperrzeitraeume() {
        Raum raum = raumKatalogService.raumAnlegen(
                new RaumDaten("A101", 30, List.of(),
                        "Seminarraum", null), admin);

        Instant april = Instant.parse("2027-04-01T08:00:00Z");
        Instant juni = Instant.parse("2027-06-01T08:00:00Z");

        raumKatalogService.raumSperren(
                raum.getId(), april,
                april.plus(1, ChronoUnit.HOURS), admin);

        raumKatalogService.raumSperren(
                raum.getId(), juni,
                juni.plus(1, ChronoUnit.HOURS), admin);

        Raum gespeichert = raumKatalogService.getRaum(raum.getId());

        assertEquals(2, gespeichert.getSperrzeitraeume().size());
    }

    @Test
    @DisplayName("SP-24: Neue Sperrung ueberschreibt alte Sperrung nicht")
    void bestehendeSperrungBleibtErhalten() {
        Raum raum = raumKatalogService.raumAnlegen(
                new RaumDaten("A101", 30, List.of(),
                        "Seminarraum", null), admin);

        Instant april = Instant.parse("2027-04-01T08:00:00Z");
        Instant juni = Instant.parse("2027-06-01T08:00:00Z");

        raum.sperren(april, april.plus(1, ChronoUnit.HOURS));
        raum.sperren(juni, juni.plus(1, ChronoUnit.HOURS));

        assertEquals(april, raum.getSperrzeitraeume().get(0).getVon());
        assertEquals(april.plus(1, ChronoUnit.HOURS),
                raum.getSperrzeitraeume().get(0).getBis());

        assertEquals(juni, raum.getSperrzeitraeume().get(1).getVon());
        assertEquals(juni.plus(1, ChronoUnit.HOURS),
                raum.getSperrzeitraeume().get(1).getBis());
    }

    @Test
    @DisplayName("SP-24: Raum bleibt zwischen Sperrzeitraeumen buchbar")
    void buchbarZwischenSperrzeitraeumen() {
        Raum raum = raumKatalogService.raumAnlegen(
                new RaumDaten("A101", 30, List.of(),
                        "Seminarraum", null), admin);

        Instant april = Instant.parse("2027-04-01T08:00:00Z");
        Instant mai = Instant.parse("2027-05-01T08:00:00Z");
        Instant juni = Instant.parse("2027-06-01T08:00:00Z");

        raumKatalogService.raumSperren(
                raum.getId(), april,
                april.plus(1, ChronoUnit.HOURS), admin);

        raumKatalogService.raumSperren(
                raum.getId(), juni,
                juni.plus(1, ChronoUnit.HOURS), admin);

        assertTrue(raum.istGesperrtImZeitraum(
                april, april.plus(1, ChronoUnit.HOURS)));

        assertTrue(raum.istGesperrtImZeitraum(
                juni, juni.plus(1, ChronoUnit.HOURS)));

        assertFalse(raum.istGesperrtImZeitraum(
                mai, mai.plus(1, ChronoUnit.HOURS)));

        Buchung buchung = buchungService.buchungAnlegen(
                new BuchungDaten(raum.getId(), mai,
                        mai.plus(1, ChronoUnit.HOURS), "SP-24"), student);

        assertEquals(BuchungStatus.GEPLANT, buchung.getStatus());
    }

    @Test
    @DisplayName("SP-24: Entsperren entfernt alle Sperrzeitraeume")
    void alleSperrungenAufheben() {
        Raum raum = raumKatalogService.raumAnlegen(
                new RaumDaten("A101", 30, List.of(),
                        "Seminarraum", null), admin);

        Instant april = Instant.parse("2027-04-01T08:00:00Z");
        Instant juni = Instant.parse("2027-06-01T08:00:00Z");

        raum.sperren(april, april.plus(1, ChronoUnit.HOURS));
        raum.sperren(juni, juni.plus(1, ChronoUnit.HOURS));

        raum.entsperren();

        assertTrue(raum.getSperrzeitraeume().isEmpty());
        assertEquals(RaumStatus.AKTIV, raum.getStatus());
    }


    private Raum testRaum(String name, int kapazitaet) {
        return raumKatalogService.raumAnlegen(
                new RaumDaten(name, kapazitaet, List.of(), "Seminarraum", null), admin);
    }

    @Test
    @DisplayName("SP-23: Neue Buchung umschließt die Sperre vollständig")
    void neueBuchungUmschliesstSperre() {
        String id = testRaum("A101", 30).getId();
        Instant ab = Instant.now().plus(1, ChronoUnit.DAYS);
        raumKatalogService.raumSperren(id, ab, ab.plusSeconds(3600), admin);
        BuchungDaten daten = new BuchungDaten(id, ab.minusSeconds(7200), ab.plusSeconds(28800), "Seminar");
        assertThrows(KonfliktFehler.class, () -> buchungService.buchungAnlegen(daten, student));
        assertTrue(buchungService.getAlleBuchungen().isEmpty());
    }

    @Test
    @DisplayName("SP-23: Abgelehnte Änderung lässt die Buchung unverändert")
    void geaenderteBuchungUmschliesstSperre() {
        String id = testRaum("A101", 30).getId();
        Instant ab = Instant.now().plus(1, ChronoUnit.DAYS);
        raumKatalogService.raumSperren(id, ab, ab.plusSeconds(3600), admin);
        Instant von = ab.plusSeconds(7200);
        Instant bis = ab.plusSeconds(10800);
        Buchung original = buchungService.buchungAnlegen(new BuchungDaten(id, von, bis, "Seminar"), student);
        BuchungAenderung neu = new BuchungAenderung(ab.minusSeconds(7200), ab.plusSeconds(28800));
        assertThrows(KonfliktFehler.class, () -> buchungService.buchungAendern(original.getId(), neu, student));
        Buchung erhalten = buchungService.getBuchung(original.getId());
        assertEquals(von, erhalten.getVon());
        assertEquals(bis, erhalten.getBis());
        assertEquals(BuchungStatus.GEPLANT, erhalten.getStatus());
        assertEquals("Seminar", erhalten.getZweck());
    }

    @Test
    @DisplayName("SP-48: Mindestens 20 Plätze schließt genau 20 ein")
    void kapazitaetsgrenzeIstInklusiv() {
        testRaum("A019", 19);
        Raum genau = testRaum("A020", 20);
        Raum mehr = testRaum("A021", 21);
        List<Raum> treffer = raumKatalogService.getRaeume(new RaumFilter(null, null, 20, null));
        assertEquals(2, treffer.size());
        assertEquals(Set.of(genau.getId(), mehr.getId()),
                Set.of(treffer.get(0).getId(), treffer.get(1).getId()));
    }

    @Test
    @DisplayName("SP-92: ADMIN darf Raum mit vergangenen Buchungen nicht loeschen")
    void raumMitVergangenenBuchungenNichtLoeschbar() {
        Raum raum = raumKatalogService.raumAnlegen(
                new RaumDaten("TEST-SP92-VERGANGEN", 20, List.of(),
                        "Seminarraum", null), admin);

        Instant start = Instant.now().minus(2, ChronoUnit.DAYS);
        Instant ende = start.plus(1, ChronoUnit.HOURS);

        Buchung buchung = new Buchung(
                "buchung-sp92-vergangen",
                raum.getId(),
                "n-stud",
                start,
                ende,
                "SP-92 Vergangene Buchung");

        buchungRepo.speichern(buchung);

        assertTrue(ende.isBefore(Instant.now()));

        assertThrows(BerechtigungsFehler.class, () ->
                raumKatalogService.raumLoeschen(raum.getId(), admin));

        assertTrue(raumRepo.findeNachId(raum.getId()).isPresent());

        Buchung erhalten = buchungRepo.findeNachId(buchung.getId()).orElseThrow();

        assertEquals(raum.getId(), erhalten.getRaumId());
        assertEquals(start, erhalten.getVon());
        assertEquals(ende, erhalten.getBis());
        assertEquals(BuchungStatus.GEPLANT, erhalten.getStatus());
        assertEquals("SP-92 Vergangene Buchung", erhalten.getZweck());
    }

}
