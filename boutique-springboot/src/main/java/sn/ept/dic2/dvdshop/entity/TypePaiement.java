package sn.ept.dic2.dvdshop.entity;

/**
 * Nature d'un paiement : location ou pénalité de retard.
 * Stocké en VARCHAR via @Enumerated(EnumType.STRING).
 */
public enum TypePaiement {
    LOCATION, PENALITE_RETARD
}
