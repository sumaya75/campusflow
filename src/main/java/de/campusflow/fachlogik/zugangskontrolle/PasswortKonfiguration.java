package de.campusflow.fachlogik.zugangskontrolle;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/** SP-21: Stellt den Passwort-Encoder (BCrypt) fuer Login und Demo-Nutzer bereit. */
@Configuration
public class PasswortKonfiguration {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
