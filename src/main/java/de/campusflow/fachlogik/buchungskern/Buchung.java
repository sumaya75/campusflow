package de.campusflow.fachlogik.buchungskern;

import java.time.Instant;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** JPA-persistierte Entitaet Buchung. */
@Entity
@Table(name = "buchungen")
public class Buchung {

    @Id
    private String id;
    private String raumId;
    private String nutzerId;
    private Instant von;
    private Instant bis;
    private String zweck;
    @Enumerated(EnumType.STRING)
    private BuchungStatus status;

    protected Buchung() {
        // Fuer JPA erforderlich
    }

    public Buchung(String id, String raumId, String nutzerId, Instant von, Instant bis, String zweck) {
        pruefeZeitraum(von, bis);
        this.id = id;
        this.raumId = raumId;
        this.nutzerId = nutzerId;
        this.von = von;
        this.bis = bis;
        this.zweck = zweck;
        this.status = BuchungStatus.GEPLANT;
    }

    public boolean ueberlapptMit(Instant andereVon, Instant andereBis) {
        return von.isBefore(andereBis) && andereVon.isBefore(bis);
    }

    /** Buchung aendern (z. B. Zeitraum verschieben). */
    public void zeitraumAendern(Instant neuesVon, Instant neuesBis) {
        pruefeZeitraum(neuesVon, neuesBis);
        this.von = neuesVon;
        this.bis = neuesBis;
    }

    /** Buchung stornieren. */
    public void stornieren() {
        this.status = BuchungStatus.STORNIERT;
    }

    private static void pruefeZeitraum(Instant von, Instant bis) {
        if (von == null || bis == null || !von.isBefore(bis)) {
            throw new IllegalArgumentException("Zeitraum ungueltig");
        }
    }

    public String getId() { return id; }
    public String getRaumId() { return raumId; }
    public String getNutzerId() { return nutzerId; }
    public Instant getVon() { return von; }
    public Instant getBis() { return bis; }
    public String getZweck() { return zweck; }
    public BuchungStatus getStatus() { return status; }
}
