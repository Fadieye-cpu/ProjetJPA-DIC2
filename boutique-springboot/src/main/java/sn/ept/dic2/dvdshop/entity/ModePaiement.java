package sn.ept.dic2.dvdshop.entity;

/**
 * Moyen de paiement.
 * Stocké en VARCHAR via @Enumerated(EnumType.STRING).
 */
public enum ModePaiement {
    ESPECES, CARTE, WAVE, ORANGE_MONEY
}
