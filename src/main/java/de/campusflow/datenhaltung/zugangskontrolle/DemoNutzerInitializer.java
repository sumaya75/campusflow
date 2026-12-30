package de.campusflow.datenhaltung.zugangskontrolle;

import de.campusflow.fachlogik.zugangskontrolle.Nutzer;
import de.campusflow.fachlogik.zugangskontrolle.Rolle;
import java.util.Set;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DemoNutzerInitializer implements ApplicationRunner {

    private final JpaNutzerRepository nutzerRepository;
    private final PasswordEncoder passwordEncoder;

    public DemoNutzerInitializer(JpaNutzerRepository nutzerRepository, PasswordEncoder passwordEncoder) {
        this.nutzerRepository = nutzerRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        // Demo-Passwoerter wie in README-Windows.md (Schnell-Login): admin / pass
        speichereFallsNeu(new Nutzer("n-1", "admin01", "Admin Verwaltung (Lukas)", Set.of(Rolle.ADMIN)), "admin");
        speichereFallsNeu(new Nutzer("n-1-alias", "admin", "Admin Verwaltung (Lukas)", Set.of(Rolle.ADMIN)), "admin");
        speichereFallsNeu(new Nutzer("n-2", "stud01", "Test Student (Anna)", Set.of(Rolle.STUDENT)), "pass");
        speichereFallsNeu(new Nutzer("n-2-alias", "student", "Test Student (Anna)", Set.of(Rolle.STUDENT)), "pass");
        speichereFallsNeu(new Nutzer("n-3", "dozent01", "Dr. Schneider (Dozent)", Set.of(Rolle.DOZENT)), "pass");
        speichereFallsNeu(new Nutzer("n-3-alias", "dozent", "Dr. Schneider (Dozent)", Set.of(Rolle.DOZENT)), "pass");
    }

    /**
     * Legt den Demo-Nutzer an, falls er fehlt. Bereits vorhandene Demo-Nutzer
     * ohne Passwort (Datenbanken von vor SP-21) erhalten nachtraeglich ihr
     * Demo-Passwort; Rollen und sonstige Daten bleiben unveraendert.
     */
    private void speichereFallsNeu(Nutzer demoNutzer, String demoPasswort) {
        nutzerRepository.findById(demoNutzer.getId()).ifPresentOrElse(vorhanden -> {
            if (vorhanden.getPasswortHash() == null) {
                vorhanden.setPasswortHash(passwordEncoder.encode(demoPasswort));
                nutzerRepository.save(vorhanden);
            }
        }, () -> {
            demoNutzer.setPasswortHash(passwordEncoder.encode(demoPasswort));
            nutzerRepository.save(demoNutzer);
        });
    }
}
