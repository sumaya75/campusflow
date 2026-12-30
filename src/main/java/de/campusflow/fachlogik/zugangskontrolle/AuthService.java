package de.campusflow.fachlogik.zugangskontrolle;

import de.campusflow.datenhaltung.zugangskontrolle.NutzerRepository;
import de.campusflow.fachlogik.gemeinsam.AuthentifizierungsFehler;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * EC-14 "Login mit Uni-Account".
 * Prueft Uni-Kennung und Passwort gegen den im NutzerRepository
 * gespeicherten BCrypt-Hash (SP-21, B-01). Das endgueltige Uni-Login-Protokoll
 * (SAML/OAuth/LDAP) ist laut EC-4 weiterhin offen; bis dahin gilt diese
 * lokale Passwortpruefung. Ein falsches Passwort fuehrt zu 401.
 *
 * Ein fehlgeschlagener Login ist ein Authentifizierungsproblem (401), keine
 * Berechtigungsfrage (403) -- daher AuthentifizierungsFehler statt
 * BerechtigungsFehler, passend zum openapi-Vertrag.
 */
@Service
public class AuthService {

    private static final long TOKEN_GUELTIGKEIT_STUNDEN = 8;

    private final NutzerRepository nutzerRepository;
    private final PasswordEncoder passwordEncoder;
    private final Map<String, TokenEintrag> tokenSpeicher = new ConcurrentHashMap<>();

    public AuthService(NutzerRepository nutzerRepository, PasswordEncoder passwordEncoder) {
        this.nutzerRepository = nutzerRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public LoginErgebnis login(String uniKennung, String credential) {
        Nutzer nutzer = nutzerRepository.findeNachUniKennung(uniKennung)
                .orElseThrow(() -> new AuthentifizierungsFehler("Login fehlgeschlagen"));

        // SP-21: Passwort gegen den gespeicherten Hash pruefen
        String hash = nutzer.getPasswortHash();
        if (credential == null || credential.isBlank() || hash == null
                || !passwordEncoder.matches(credential, hash)) {
            throw new AuthentifizierungsFehler("Login fehlgeschlagen");
        }

        String token = UUID.randomUUID().toString();
        Instant gueltigBis = Instant.now().plus(TOKEN_GUELTIGKEIT_STUNDEN, ChronoUnit.HOURS);
        tokenSpeicher.put(token, new TokenEintrag(nutzer, gueltigBis));
        return new LoginErgebnis(nutzer, token, gueltigBis);
    }

    /** Wird von den Controllern genutzt, um aus dem Bearer-Token den Nutzer aufzuloesen. */
    public Optional<Nutzer> nutzerFuerToken(String token) {
        TokenEintrag eintrag = tokenSpeicher.get(token);
        if (eintrag == null || eintrag.gueltigBis.isBefore(Instant.now())) {
            return Optional.empty();
        }
        return Optional.of(eintrag.nutzer);
    }

    private record TokenEintrag(Nutzer nutzer, Instant gueltigBis) {}

    public record LoginErgebnis(Nutzer nutzer, String token, Instant gueltigBis) {}
}
