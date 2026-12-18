package sn.ept.dic2.dvdshop.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import sn.ept.dic2.dvdshop.entity.Acteur;
import sn.ept.dic2.dvdshop.entity.Bonus;
import sn.ept.dic2.dvdshop.entity.Categorie;
import sn.ept.dic2.dvdshop.entity.Classification;
import sn.ept.dic2.dvdshop.entity.Film;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

/** DTO d'entrée (POST/PUT) et de sortie pour un film du catalogue. */
public final class FilmDto {

    private FilmDto() {
    }

    public record Requete(
            @NotBlank @Size(max = 200) String titre,
            @Size(max = 2000) String description,
            @Min(1888) @Max(2100) Integer anneeSortie,
            @Min(1) Integer dureeMinutes,
            Classification classification,
            @NotNull @PositiveOrZero BigDecimal coutRemplacement,
            @NotNull Long langueId,
            Long langueOriginaleId,
            Set<Bonus> bonus,
            Set<Long> acteurIds,
            Set<Long> categorieIds) {
    }

    public record Reponse(
            Long id,
            String titre,
            String description,
            Integer anneeSortie,
            Integer dureeMinutes,
            Classification classification,
            BigDecimal coutRemplacement,
            String langue,
            String langueOriginale,
            Set<Bonus> bonus,
            List<String> acteurs,
            List<String> categories) {

        public static Reponse from(Film f) {
            return new Reponse(f.getId(), f.getTitre(), f.getDescription(), f.getAnneeSortie(),
                    f.getDureeMinutes(), f.getClassification(), f.getCoutRemplacement(),
                    f.getLangue().getNom(),
                    f.getLangueOriginale() == null ? null : f.getLangueOriginale().getNom(),
                    Set.copyOf(f.getBonus()),
                    f.getActeurs().stream().map(Acteur::getNomComplet).sorted().toList(),
                    f.getCategories().stream().map(Categorie::getNom).sorted().toList());
        }
    }
}
