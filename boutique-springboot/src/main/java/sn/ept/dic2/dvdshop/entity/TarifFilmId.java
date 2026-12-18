package sn.ept.dic2.dvdshop.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

/**
 * Clé primaire composée de TarifFilm : (boutique_id, film_id).
 * Une classe de clé doit être Serializable et définir equals/hashCode sur ses champs.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@Embeddable
public class TarifFilmId implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "boutique_id")
    private Long boutiqueId;

    @Column(name = "film_id")
    private Long filmId;
}
