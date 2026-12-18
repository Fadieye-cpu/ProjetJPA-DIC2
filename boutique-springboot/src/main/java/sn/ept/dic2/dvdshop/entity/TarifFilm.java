package sn.ept.dic2.dvdshop.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Tarif d'un film DANS UNE BOUTIQUE (l'ancien modèle avait un prix unique sur film).
 *
 * Clé composée @EmbeddedId (boutique_id, film_id) dérivée des deux associations
 * grâce à @MapsId : on renseigne boutique et film, Hibernate remplit l'id.
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "tarif_film")
public class TarifFilm {

    @EmbeddedId
    private TarifFilmId id = new TarifFilmId();

    @MapsId("boutiqueId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "boutique_id")
    private Boutique boutique;

    @MapsId("filmId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "film_id")
    private Film film;

    @Column(name = "prix_location", nullable = false, precision = 10, scale = 2)
    private BigDecimal prixLocation;

    @Column(name = "duree_location_jours", nullable = false)
    private Integer dureeLocationJours;

    @Column(name = "penalite_retard_par_jour", nullable = false, precision = 10, scale = 2)
    private BigDecimal penaliteRetardParJour;

    public TarifFilm(Boutique boutique, Film film, BigDecimal prixLocation,
                     Integer dureeLocationJours, BigDecimal penaliteRetardParJour) {
        this.boutique = boutique;
        this.film = film;
        this.prixLocation = prixLocation;
        this.dureeLocationJours = dureeLocationJours;
        this.penaliteRetardParJour = penaliteRetardParJour;
    }
}
