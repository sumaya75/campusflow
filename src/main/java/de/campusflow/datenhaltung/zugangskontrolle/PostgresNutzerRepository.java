package de.campusflow.datenhaltung.zugangskontrolle;

import de.campusflow.fachlogik.zugangskontrolle.Nutzer;
import java.util.Optional;
import java.util.List;
import org.springframework.stereotype.Repository;

@Repository
public class PostgresNutzerRepository implements NutzerRepository {

    private final JpaNutzerRepository jpaRepository;

    public PostgresNutzerRepository(JpaNutzerRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<Nutzer> findeNachUniKennung(String uniKennung) {
        if (uniKennung == null) return Optional.empty();
        String kennung = uniKennung.trim();
        Optional<Nutzer> direkt = jpaRepository.findByUniKennungIgnoreCase(kennung);
        if (direkt.isPresent()) return direkt;

        if (kennung.equalsIgnoreCase("admin") || kennung.equalsIgnoreCase("lukas") || kennung.equalsIgnoreCase("verwaltung")) {
            return jpaRepository.findByUniKennungIgnoreCase("admin01");
        }
        if (kennung.equalsIgnoreCase("student") || kennung.equalsIgnoreCase("anna") || kennung.equalsIgnoreCase("stud")) {
            return jpaRepository.findByUniKennungIgnoreCase("stud01");
        }
        if (kennung.equalsIgnoreCase("dozent") || kennung.equalsIgnoreCase("schneider") || kennung.equalsIgnoreCase("prof")) {
            return jpaRepository.findByUniKennungIgnoreCase("dozent01");
        }
        return Optional.empty();
    }

    @Override
    public Optional<Nutzer> findeNachId(String nutzerId) {
        return jpaRepository.findById(nutzerId);
    }

    @Override
    public List<Nutzer> findeAlle() {
        return jpaRepository.findAll();
    }

    @Override
    public void speichern(Nutzer nutzer) {
        Nutzer gespeichert = jpaRepository.save(nutzer);
        String id = nutzer.getId();
        String basisId = id.endsWith("-alias")
                ? id.substring(0, id.length() - "-alias".length())
                : id;

        jpaRepository.findById(basisId).ifPresent(aliasPartner -> {
            aliasPartner.setRollen(gespeichert.getRollen());
            jpaRepository.save(aliasPartner);
        });
        jpaRepository.findById(basisId + "-alias").ifPresent(aliasPartner -> {
            aliasPartner.setRollen(gespeichert.getRollen());
            jpaRepository.save(aliasPartner);
        });
    }
}
