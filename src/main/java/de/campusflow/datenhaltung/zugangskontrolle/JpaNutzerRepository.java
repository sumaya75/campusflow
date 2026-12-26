package de.campusflow.datenhaltung.zugangskontrolle;

import de.campusflow.fachlogik.zugangskontrolle.Nutzer;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaNutzerRepository extends JpaRepository<Nutzer, String> {
    Optional<Nutzer> findByUniKennungIgnoreCase(String uniKennung);
}
