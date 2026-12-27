package de.campusflow.datenhaltung.buchungskern;

import de.campusflow.fachlogik.buchungskern.Buchung;
import de.campusflow.fachlogik.buchungskern.BuchungStatus;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class PostgresBuchungRepository implements BuchungRepository {

    private final JpaBuchungRepository jpaRepository;

    public PostgresBuchungRepository(JpaBuchungRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public void speichern(Buchung buchung) {
        jpaRepository.save(buchung);
    }

    @Override
    public Optional<Buchung> findeNachId(String buchungId) {
        return jpaRepository.findById(buchungId);
    }

    @Override
    public List<Buchung> findeNachNutzer(String nutzerId) {
        return jpaRepository.findAll().stream()
                .filter(buchung -> buchung.getNutzerId().equals(nutzerId))
                .toList();
    }

    @Override
    public List<Buchung> findeNachRaum(String raumId) {
        return jpaRepository.findAll().stream()
                .filter(buchung -> buchung.getRaumId().equals(raumId))
                .toList();
    }

    @Override
    public List<Buchung> findeAlle() {
        return jpaRepository.findAll();
    }

    @Override
    public List<Buchung> findeUeberlappende(String raumId, Instant von, Instant bis,
                                            String ausgenommenBuchungId) {
        return jpaRepository.findAll().stream()
                .filter(buchung -> buchung.getRaumId().equals(raumId))
                .filter(buchung -> buchung.getStatus() == BuchungStatus.GEPLANT)
                .filter(buchung -> ausgenommenBuchungId == null
                        || !buchung.getId().equals(ausgenommenBuchungId))
                .filter(buchung -> buchung.ueberlapptMit(von, bis))
                .toList();
    }
}
