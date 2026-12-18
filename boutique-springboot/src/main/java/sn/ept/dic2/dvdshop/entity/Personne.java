package sn.ept.dic2.dvdshop.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Racine de l'héritage Personne -> Client / Employe.
 *
 * Stratégie JOINED : une table "personne" avec les attributs communs, et une table par
 * sous-classe ("client", "employe") dont la clé primaire est aussi une clé étrangère
 * vers personne.id. Modèle normalisé : chaque sous-classe peut avoir ses colonnes
 * NOT NULL et ses propres FK (impossible en SINGLE_TABLE), et l'IDENTITY de MySQL
 * reste utilisable (impossible en TABLE_PER_CLASS). Voir docs/modele.md §3.2.
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "personne")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Personne extends Horodatage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "prenom", nullable = false, length = 60)
    private String prenom;

    @Column(name = "nom", nullable = false, length = 60)
    private String nom;

    @Column(name = "email", unique = true, length = 120)
    private String email;

    @Column(name = "telephone", length = 30)
    private String telephone;

    @Embedded
    private Adresse adresse;

    @Column(name = "actif", nullable = false)
    private boolean actif = true;

    public String getNomComplet() {
        return prenom + " " + nom;
    }
}
