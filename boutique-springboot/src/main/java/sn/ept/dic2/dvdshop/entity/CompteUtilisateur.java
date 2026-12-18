package sn.ept.dic2.dvdshop.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Compte de connexion d'un employé. Remplace staff.username / staff.password :
 * login UNIQUE et mot de passe hashé en BCrypt (salé) au lieu de SHA-1 non salé.
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "compte_utilisateur")
public class CompteUtilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "login", nullable = false, unique = true, length = 50)
    private String login;

    /** Hash BCrypt ($2a$10$…, 60 caractères). Jamais renvoyé par l'API. */
    @JsonIgnore
    @Column(name = "mot_de_passe_hash", nullable = false, length = 60)
    private String motDePasseHash;

    @Column(name = "derniere_connexion")
    private LocalDateTime derniereConnexion;

    @Column(name = "actif", nullable = false)
    private boolean actif = true;

    public CompteUtilisateur(String login, String motDePasseHash) {
        this.login = login;
        this.motDePasseHash = motDePasseHash;
    }
}
