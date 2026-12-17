package de.campusflow.datenhaltung.raumkatalog;

import de.campusflow.fachlogik.raumkatalog.Raum;
import de.campusflow.fachlogik.raumkatalog.RaumFilter;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public class PostgresRaumRepository implements RaumRepository {

    private final JpaRaumRepository jpaRepository;

    public PostgresRaumRepository(JpaRaumRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public void speichern(Raum raum) {
        jpaRepository.save(raum);
    }

    @Override
    public Optional<Raum> findeNachId(String raumId) {
        return jpaRepository.findById(raumId);
    }

    @Override
    public List<Raum> findeAlle(RaumFilter filter) {
        return jpaRepository.findAll().stream()
            .filter(r -> filter.gebaeude() == null
                || filter.gebaeude().equalsIgnoreCase(r.getGebaeude()))
            .filter(r -> filter.kategorie() == null
                || filter.kategorie().equals(r.getKategorie()))
            .filter(r -> filter.minKapazitaet() == null
                || r.getKapazitaet() >= filter.minKapazitaet())
            .filter(r -> filter.ausstattungsMerkmal() == null
                || r.getAusstattung().contains(filter.ausstattungsMerkmal()))
            .toList();
    }

    @Override
    public void loeschen(String raumId) {
        jpaRepository.deleteById(raumId);
    }
}
