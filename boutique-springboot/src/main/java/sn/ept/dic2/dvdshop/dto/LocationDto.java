package sn.ept.dic2.dvdshop.dto;

import jakarta.validation.constraints.NotNull;
import sn.ept.dic2.dvdshop.entity.Location;
import sn.ept.dic2.dvdshop.entity.ModePaiement;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** DTO pour louer / retourner un exemplaire. */
public final class LocationDto {

    private LocationDto() {
    }

    /** POST /api/locations : louer un exemplaire. mode par défaut : ESPECES. */
    public record Louer(
            @NotNull Long exemplaireId,
            @NotNull Long clientId,
            Long employeId,
            ModePaiement mode) {
    }

    /** PUT /api/locations/{id}/retour : corps facultatif (mode de paiement de la pénalité). */
    public record Retourner(
            Long employeId,
            ModePaiement mode) {
    }

    public record Reponse(
            Long id,
            Long exemplaireId,
            String codeBarre,
            Long filmId,
            String filmTitre,
            Long boutiqueId,
            String boutiqueNom,
            Long clientId,
            String clientNom,
            LocalDateTime dateLocation,
            LocalDateTime dateRetourPrevue,
            LocalDateTime dateRetour,
            BigDecimal prixLocation,
            BigDecimal penalite,
            boolean enCours) {

        public static Reponse from(Location l) {
            return new Reponse(l.getId(),
                    l.getExemplaire().getId(), l.getExemplaire().getCodeBarre(),
                    l.getExemplaire().getFilm().getId(), l.getExemplaire().getFilm().getTitre(),
                    l.getBoutique().getId(), l.getBoutique().getNom(),
                    l.getClient().getId(), l.getClient().getNomComplet(),
                    l.getDateLocation(), l.getDateRetourPrevue(), l.getDateRetour(),
                    l.getPrixLocation(), l.getPenalite(), l.estEnCours());
        }
    }
}
