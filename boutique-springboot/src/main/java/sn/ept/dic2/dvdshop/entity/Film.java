package sn.ept.dic2.dvdshop.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Film du CATALOGUE COMMUN à toutes les boutiques. Le film ne porte plus de prix :
 * le tarif dépend de la boutique (TarifFilm). Le stock physique est dans Exemplaire.
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "film", indexes = @Index(name = "idx_film_titre", columnList = "titre"))
@NamedQuery(name = "Film.findByCategorie",
        query = "SELECT f FROM Film f JOIN f.categories c WHERE c.nom = :nom ORDER BY f.titre")
public class Film extends Horodatage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "titre", nullable = false, length = 200)
    private String titre;

    @Column(name = "description", length = 2000)
    private String description;

    /** Remplace le type MySQL YEAR (limité à 1901-2155) */
    @Column(name = "annee_sortie")
    private Integer anneeSortie;

    @Column(name = "duree_minutes")
    private Integer dureeMinutes;

    /** Remplace l'ENUM('G','PG','PG-13','R','NC-17') : pas besoin d'AttributeConverter */
    @Enumerated(EnumType.STRING)
    @Column(name = "classification", length = 10)
    private Classification classification;

    /** Prix facturé au client en cas de perte (identique dans toutes les boutiques) */
    @Column(name = "cout_remplacement", nullable = false, precision = 10, scale = 2)
    private BigDecimal coutRemplacement;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "langue_id", nullable = false)
    private Langue langue;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "langue_originale_id")
    private Langue langueOriginale;

    /**
     * Remplace la colonne SET MySQL special_features : une ligne par bonus dans la
     * table film_bonus (film_id, bonus) -> 1re forme normale respectée.
     */
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "film_bonus", joinColumns = @JoinColumn(name = "film_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "bonus", length = 30, nullable = false)
    private Set<Bonus> bonus = new LinkedHashSet<>();

    /** Côté propriétaire du @ManyToMany : c'est lui qui écrit dans film_acteur */
    @ManyToMany
    @JoinTable(name = "film_acteur",
            joinColumns = @JoinColumn(name = "film_id"),
            inverseJoinColumns = @JoinColumn(name = "acteur_id"))
    private Set<Acteur> acteurs = new LinkedHashSet<>();

    @ManyToMany
    @JoinTable(name = "film_categorie",
            joinColumns = @JoinColumn(name = "film_id"),
            inverseJoinColumns = @JoinColumn(name = "categorie_id"))
    private Set<Categorie> categories = new LinkedHashSet<>();

    @JsonIgnore
    @OneToMany(mappedBy = "film")
    private Set<Exemplaire> exemplaires = new LinkedHashSet<>();

    @JsonIgnore
    @OneToMany(mappedBy = "film")
    private Set<TarifFilm> tarifs = new LinkedHashSet<>();

    // Méthodes utilitaires : maintiennent les deux côtés des associations en mémoire
    public void ajouterActeur(Acteur acteur) {
        acteurs.add(acteur);
        acteur.getFilms().add(this);
    }

    public void ajouterCategorie(Categorie categorie) {
        categories.add(categorie);
        categorie.getFilms().add(this);
    }
}
