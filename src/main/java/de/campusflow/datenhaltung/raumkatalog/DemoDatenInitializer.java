package de.campusflow.datenhaltung.raumkatalog;

import de.campusflow.fachlogik.raumkatalog.Raum;
import de.campusflow.fachlogik.raumkatalog.RaumStatus;
import java.util.List;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DemoDatenInitializer implements ApplicationRunner {

    private final JpaRaumRepository raumRepository;

    public DemoDatenInitializer(JpaRaumRepository raumRepository) {
        this.raumRepository = raumRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        demoRaeume().stream()
                .filter(raum -> !raumRepository.existsById(raum.getId()))
                .forEach(raumRepository::save);
    }

    private List<Raum> demoRaeume() {
        return List.of(
                new Raum("room-101", "Hörsaal Erle (A101)", 120,
                        List.of("Beamer", "Mikrofon", "Klimaanlage", "Barrierefrei"),
                        "Hörsaal", "Haus A", RaumStatus.AKTIV),
                new Raum("room-102", "Seminarraum B204", 25,
                        List.of("Beamer", "Whiteboard"),
                        "Seminarraum", "Haus B", RaumStatus.AKTIV),
                new Raum("room-103", "IT-Labor & PC-Pool C01", 30,
                        List.of("PCs", "Beamer", "Klimaanlage", "LAN"),
                        "Labor", "Haus C", RaumStatus.AKTIV),
                new Raum("room-104", "Besprechungsraum A012", 12,
                        List.of("Whiteboard", "Videokonferenz-System"),
                        "Besprechung", "Haus A", RaumStatus.GESPERRT),
                new Raum("room-105", "Projektraum B105", 16,
                        List.of("Whiteboard", "Smartboard", "Barrierefrei"),
                        "Projektraum", "Haus B", RaumStatus.AKTIV));
    }
}
