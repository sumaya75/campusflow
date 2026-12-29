package de.campusflow.fachlogik.zugangskontrolle;

import de.campusflow.datenhaltung.zugangskontrolle.NutzerRepository;
import de.campusflow.fachlogik.gemeinsam.BerechtigungsFehler;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RollenVerwaltungServiceTest {

    private final NutzerRepository repository =
            mock(NutzerRepository.class);

    private final RollenVerwaltungService service =
            new RollenVerwaltungService(repository,
                    new RollenBasierterBerechtigungsPruefer());

    private final Nutzer admin =
            new Nutzer("n-1", "admin", "Admin", Set.of(Rolle.ADMIN));

    private final Nutzer student =
            new Nutzer("n-2", "student", "Student", Set.of(Rolle.STUDENT));

    private final Nutzer dozent =
            new Nutzer("n-3", "dozent", "Dozent", Set.of(Rolle.DOZENT));

    @Test
    void adminDarfNutzerAuflisten() {
        when(repository.findeAlle())
                .thenReturn(List.of(admin, student, dozent));

        assertEquals(List.of(admin, student, dozent),
                service.nutzerAuflisten(admin));

        verify(repository).findeAlle();
    }

    @Test
    void studentDarfNutzerNichtAuflisten() {
        assertThrows(BerechtigungsFehler.class,
                () -> service.nutzerAuflisten(student));

        verifyNoInteractions(repository);
    }

    @Test
    void dozentDarfNutzerNichtAuflisten() {
        assertThrows(BerechtigungsFehler.class,
                () -> service.nutzerAuflisten(dozent));

        verifyNoInteractions(repository);
    }

    @Test
    void adminDarfRollenZuweisen() {
        when(repository.findeNachId("n-3"))
                .thenReturn(Optional.of(dozent));

        Set<Rolle> neueRollen = Set.of(Rolle.DOZENT, Rolle.ADMIN);

        service.rollenZuweisen("n-3", neueRollen, admin);

        assertEquals(neueRollen, dozent.getRollen());
        verify(repository).speichern(dozent);
    }

    @Test
    void studentDarfKeineRollenZuweisen() {
        assertThrows(BerechtigungsFehler.class,
                () -> service.rollenZuweisen(
                        "n-3", Set.of(Rolle.ADMIN), student));

        assertEquals(Set.of(Rolle.DOZENT), dozent.getRollen());
        verifyNoInteractions(repository);
    }
}
