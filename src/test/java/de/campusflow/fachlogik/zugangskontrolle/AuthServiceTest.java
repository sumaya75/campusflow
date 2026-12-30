package de.campusflow.fachlogik.zugangskontrolle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import de.campusflow.datenhaltung.zugangskontrolle.NutzerRepository;
import de.campusflow.fachlogik.gemeinsam.AuthentifizierungsFehler;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/** SP-21 (B-01): Login nur mit korrektem Passwort. */
class AuthServiceTest {

    private final PasswordEncoder encoder = new BCryptPasswordEncoder();
    private final List<Nutzer> nutzer = new ArrayList<>();
    private AuthService authService;

    @BeforeEach
    void setUp() {
        Nutzer admin = new Nutzer("n-1-alias", "admin", "Admin", Set.of(Rolle.ADMIN));
        admin.setPasswortHash(encoder.encode("admin"));
        Nutzer ohnePasswort = new Nutzer("n-x", "ohnepw", "Ohne Passwort", Set.of(Rolle.STUDENT));
        nutzer.add(admin);
        nutzer.add(ohnePasswort);

        NutzerRepository repo = new NutzerRepository() {
            public Optional<Nutzer> findeNachUniKennung(String k) {
                return nutzer.stream().filter(n -> n.getUniKennung().equals(k)).findFirst();
            }
            public Optional<Nutzer> findeNachId(String id) {
                return nutzer.stream().filter(n -> n.getId().equals(id)).findFirst();
            }
            public List<Nutzer> findeAlle() {
                return nutzer;
            }
            public void speichern(Nutzer n) {
                nutzer.add(n);
            }
        };
        authService = new AuthService(repo, encoder);
    }

    @Test
    void loginMitKorrektemPasswortGelingt() {
        AuthService.LoginErgebnis ergebnis = authService.login("admin", "admin");
        assertNotNull(ergebnis.token());
        assertEquals("admin", ergebnis.nutzer().getUniKennung());
    }

    @Test
    void loginMitFalschemPasswortWirdAbgelehnt() {
        assertThrows(AuthentifizierungsFehler.class, () -> authService.login("admin", "falsch123"));
    }

    @Test
    void loginMitLeeremPasswortWirdAbgelehnt() {
        assertThrows(AuthentifizierungsFehler.class, () -> authService.login("admin", " "));
    }

    @Test
    void loginOhneGespeichertesPasswortWirdAbgelehnt() {
        assertThrows(AuthentifizierungsFehler.class, () -> authService.login("ohnepw", "irgendwas"));
    }

    @Test
    void loginMitUnbekannterKennungWirdAbgelehnt() {
        assertThrows(AuthentifizierungsFehler.class, () -> authService.login("gibtsnicht", "admin"));
    }
}
