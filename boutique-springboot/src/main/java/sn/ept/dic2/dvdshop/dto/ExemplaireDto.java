package sn.ept.dic2.dvdshop.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import sn.ept.dic2.dvdshop.entity.EtatExemplaire;
import sn.ept.dic2.dvdshop.entity.Exemplaire;

import java.time.LocalDate;

public final class ExemplaireDto {

    private ExemplaireDto() {
    }

    /** POST /api/exemplaires/{id}/transfert */
    public record Transferer(
            @NotNull Long boutiqueDestinationId,
            Long employeId,
            @Size(max = 255) String motif) {
    }

    public record Reponse(
            Long id,
            String codeBarre,
            EtatExemplaire etat,
            LocalDate dateAcquisition,
            int nombreLocations,
            Long filmId,
            String filmTitre,
            Long boutiqueId,
            String boutiqueNom) {

        public static Reponse from(Exemplaire e) {
            return new Reponse(e.getId(), e.getCodeBarre(), e.getEtat(), e.getDateAcquisition(),
                    e.getNombreLocations(), e.getFilm().getId(), e.getFilm().getTitre(),
                    e.getBoutique().getId(), e.getBoutique().getNom());
        }
    }
}
