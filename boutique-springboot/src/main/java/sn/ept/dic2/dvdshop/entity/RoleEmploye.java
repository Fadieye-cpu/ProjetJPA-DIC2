package sn.ept.dic2.dvdshop.entity;

/**
 * Rôle d'un employé dans sa boutique (absent de l'ancien modèle).
 * Stocké en VARCHAR via @Enumerated(EnumType.STRING).
 */
public enum RoleEmploye {
    GERANT, VENDEUR, MAGASINIER, ADMIN
}
