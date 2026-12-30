package de.campusflow.fachlogik.zugangskontrolle;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

/** Nutzer im Sinne von EC-4. */
@Entity
@Table(name = "nutzer")
public class Nutzer {

    @Id
    private String id;
    private String uniKennung;
    private String name;

    /** SP-21: Passwort nur als BCrypt-Hash, nie im Klartext. */
    @Column(name = "passwort_hash")
    private String passwortHash;

    @Transient
    private Set<Rolle> rollen;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "nutzer_rollen", joinColumns = @JoinColumn(name = "nutzer_id"))
    @Column(name = "rolle")
    private Set<String> rollenNamen;

    public Nutzer(String id, String uniKennung, String name, Set<Rolle> rollen) {
        this.id = id;
        this.uniKennung = uniKennung;
        this.name = name;
        this.rollen = new HashSet<>(rollen);
        this.rollenNamen = rollen.stream().map(Rolle::getName).collect(Collectors.toSet());
    }

    protected Nutzer() {
        this.rollen = new HashSet<>();
        this.rollenNamen = new HashSet<>();
    }

    public String getId() {
        return id;
    }

    public String getUniKennung() {
        return uniKennung;
    }

    public String getName() {
        return name;
    }

    public String getPasswortHash() {
        return passwortHash;
    }

    public void setPasswortHash(String passwortHash) {
        this.passwortHash = passwortHash;
    }

    public Set<Rolle> getRollen() {
        if (rollen.isEmpty() && rollenNamen != null) {
            rollen.addAll(rollenNamen.stream().map(Rolle::new).collect(Collectors.toSet()));
        }
        return new HashSet<>(rollen);
    }

    /** EC-15: Rollen eines Nutzers ersetzen. */
    public void setRollen(Set<Rolle> neueRollen) {
        this.rollen.clear();
        this.rollen.addAll(neueRollen);
        this.rollenNamen.clear();
        this.rollenNamen.addAll(neueRollen.stream().map(Rolle::getName).collect(Collectors.toSet()));
    }

    public void setStammdaten(String uniKennung, String name) {
        this.uniKennung = uniKennung;
        this.name = name;
    }
}
