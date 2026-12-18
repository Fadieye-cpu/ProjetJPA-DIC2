package sn.ept.dic2.dvdshop.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Enseigne (réseau de boutiques d'un même propriétaire). Notion absente de l'ancien modèle.
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "enseigne")
public class Enseigne extends Horodatage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nom", nullable = false, unique = true, length = 100)
    private String nom;

    @Column(name = "proprietaire", nullable = false, length = 150)
    private String proprietaire;

    /** Numéro d'identification fiscale (Sénégal). */
    @Column(name = "ninea", length = 30)
    private String ninea;

    @Column(name = "telephone", length = 30)
    private String telephone;

    @Column(name = "email", length = 120)
    private String email;

    // Plusieurs @Embedded du même type seraient en conflit de colonnes : on renomme
    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "rue", column = @Column(name = "siege_rue", length = 150)),
            @AttributeOverride(name = "complement", column = @Column(name = "siege_complement", length = 150)),
            @AttributeOverride(name = "quartier", column = @Column(name = "siege_quartier", length = 80)),
            @AttributeOverride(name = "ville", column = @Column(name = "siege_ville", length = 80)),
            @AttributeOverride(name = "codePostal", column = @Column(name = "siege_code_postal", length = 20)),
            @AttributeOverride(name = "pays", column = @Column(name = "siege_pays", length = 80))
    })
    private Adresse adresseSiege;

    /** Côté inverse de Boutique.enseigne */
    @JsonIgnore
    @OneToMany(mappedBy = "enseigne")
    private Set<Boutique> boutiques = new LinkedHashSet<>();

    /** Côté inverse de Client.enseigne : le client est inscrit au niveau de l'enseigne */
    @JsonIgnore
    @OneToMany(mappedBy = "enseigne")
    private Set<Client> clients = new LinkedHashSet<>();

    public Enseigne(String nom, String proprietaire) {
        this.nom = nom;
        this.proprietaire = proprietaire;
    }
}
