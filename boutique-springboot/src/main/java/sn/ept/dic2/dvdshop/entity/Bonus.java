package sn.ept.dic2.dvdshop.entity;

/**
 * Bonus du DVD (remplace la colonne SET MySQL stock.film.special_features).
 * Stocké en VARCHAR via @Enumerated(EnumType.STRING).
 */
public enum Bonus {
    BANDE_ANNONCE, COMMENTAIRES, SCENES_COUPEES, COULISSES
}
