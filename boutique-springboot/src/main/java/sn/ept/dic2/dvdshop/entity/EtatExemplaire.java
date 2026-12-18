package sn.ept.dic2.dvdshop.entity;

import java.util.EnumSet;
import java.util.Set;

/**
 * État physique d'un exemplaire (l'ancien modèle n'avait aucun état).
 * Stocké en VARCHAR via @Enumerated(EnumType.STRING).
 */
public enum EtatExemplaire {
    BON, ABIME, PERDU, RETIRE;

    /** États dans lesquels un exemplaire peut être loué. */
    public static Set<EtatExemplaire> louables() {
        return EnumSet.of(BON, ABIME);
    }

    public boolean estLouable() {
        return louables().contains(this);
    }
}
