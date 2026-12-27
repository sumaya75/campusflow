package de.campusflow.datenhaltung.buchungskern;

import de.campusflow.fachlogik.buchungskern.Buchung;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaBuchungRepository extends JpaRepository<Buchung, String> {
}
