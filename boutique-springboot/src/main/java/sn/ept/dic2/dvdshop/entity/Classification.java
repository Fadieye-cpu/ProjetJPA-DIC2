package sn.ept.dic2.dvdshop.entity;

/**
 * Classification MPAA du film (remplace l'ENUM MySQL stock.film.rating).
 * Stocké en VARCHAR via @Enumerated(EnumType.STRING).
 */
public enum Classification {
    G, PG, PG_13, R, NC_17
}
