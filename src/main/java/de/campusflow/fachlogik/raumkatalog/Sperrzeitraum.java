package de.campusflow.fachlogik.raumkatalog;

import java.time.Instant;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Column;

@Embeddable
public class Sperrzeitraum {

    @Column(name = "sperr_von")
    private Instant von;

    @Column(name = "sperr_bis")
    private Instant bis;

    protected Sperrzeitraum() {
        // Fuer JPA erforderlich
    }

    public Sperrzeitraum(Instant von, Instant bis) {
        if (von == null || bis == null || !von.isBefore(bis)) {
            throw new IllegalArgumentException(
                "Sperrzeitraum ungueltig: Start muss vor Ende liegen");
        }
        this.von = von;
        this.bis = bis;
    }

    public Instant getVon() {
        return von;
    }

    public Instant getBis() {
        return bis;
    }

    public boolean enthaelt(Instant zeitpunkt) {
        return !zeitpunkt.isBefore(von)
                && zeitpunkt.isBefore(bis);
    }

    public boolean ueberlappt(Instant start, Instant ende) {
        return start.isBefore(bis) && ende.isAfter(von);
    }
}
