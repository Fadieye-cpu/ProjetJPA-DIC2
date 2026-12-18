package sn.ept.dic2.dvdshop.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Adresse en objet-valeur @Embeddable : ses colonnes sont intégrées à la table de
 * l'entité propriétaire (personne, boutique, enseigne). Il n'y a plus de table
 * "address" partagée : modifier l'adresse d'un client ne touche jamais celle d'une
 * boutique.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Embeddable
public class Adresse {

    @Column(name = "rue", length = 150)
    private String rue;

    @Column(name = "complement", length = 150)
    private String complement;

    @Column(name = "quartier", length = 80)
    private String quartier;

    @Column(name = "ville", length = 80)
    private String ville;

    @Column(name = "code_postal", length = 20)
    private String codePostal;

    @Column(name = "pays", length = 80)
    private String pays;
}
