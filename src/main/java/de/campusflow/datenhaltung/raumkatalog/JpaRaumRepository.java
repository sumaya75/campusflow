package de.campusflow.datenhaltung.raumkatalog;

import de.campusflow.fachlogik.raumkatalog.Raum;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaRaumRepository
        extends JpaRepository<Raum, String> {
}
