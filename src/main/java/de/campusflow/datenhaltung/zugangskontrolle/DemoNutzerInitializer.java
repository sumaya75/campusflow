package de.campusflow.datenhaltung.zugangskontrolle;

import de.campusflow.fachlogik.zugangskontrolle.Nutzer;
import de.campusflow.fachlogik.zugangskontrolle.Rolle;
import java.util.Set;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DemoNutzerInitializer implements ApplicationRunner {

    private final JpaNutzerRepository nutzerRepository;

    public DemoNutzerInitializer(JpaNutzerRepository nutzerRepository) {
        this.nutzerRepository = nutzerRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        speichereFallsNeu(new Nutzer("n-1", "admin01", "Admin Verwaltung (Lukas)", Set.of(Rolle.ADMIN)));
        speichereFallsNeu(new Nutzer("n-1-alias", "admin", "Admin Verwaltung (Lukas)", Set.of(Rolle.ADMIN)));
        speichereFallsNeu(new Nutzer("n-2", "stud01", "Test Student (Anna)", Set.of(Rolle.STUDENT)));
        speichereFallsNeu(new Nutzer("n-2-alias", "student", "Test Student (Anna)", Set.of(Rolle.STUDENT)));
        speichereFallsNeu(new Nutzer("n-3", "dozent01", "Dr. Schneider (Dozent)", Set.of(Rolle.DOZENT)));
        speichereFallsNeu(new Nutzer("n-3-alias", "dozent", "Dr. Schneider (Dozent)", Set.of(Rolle.DOZENT)));
    }

    private void speichereFallsNeu(Nutzer demoNutzer) {
        if (!nutzerRepository.existsById(demoNutzer.getId())) {
            nutzerRepository.save(demoNutzer);
        }
    }
}
