package sn.ept.dic2.dvdshop.dto;

import java.math.BigDecimal;

/**
 * Projection JPQL "SELECT new ...ChiffreAffairesDto(...)" de PaiementRepository.
 * SUM vaut NULL pour une boutique sans paiement : on le remplace par 0.
 */
public record ChiffreAffairesDto(Long boutiqueId, String boutiqueNom, Long nombrePaiements, BigDecimal total) {

    public ChiffreAffairesDto {
        if (total == null) {
            total = BigDecimal.ZERO;
        }
    }
}
