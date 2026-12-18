package sn.ept.dic2.dvdshop.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import sn.ept.dic2.dvdshop.entity.Boutique;

/** DTO d'entrée (POST/PUT) et de sortie pour une boutique. */
public final class BoutiqueDto {

    private BoutiqueDto() {
    }

    public record Requete(
            @NotBlank @Size(max = 20) String code,
            @NotBlank @Size(max = 100) String nom,
            @Size(max = 30) String telephone,
            @Valid AdresseDto adresse,
            @NotNull Long enseigneId,
            Boolean active) {
    }

    public record Reponse(
            Long id,
            String code,
            String nom,
            String telephone,
            AdresseDto adresse,
            boolean active,
            Long enseigneId,
            String enseigneNom) {

        public static Reponse from(Boutique b) {
            return new Reponse(b.getId(), b.getCode(), b.getNom(), b.getTelephone(),
                    AdresseDto.from(b.getAdresse()), b.isActive(),
                    b.getEnseigne().getId(), b.getEnseigne().getNom());
        }
    }
}
