package sn.ept.dic2.dvdshop.dto;

import jakarta.validation.constraints.Size;
import sn.ept.dic2.dvdshop.entity.Adresse;

public record AdresseDto(
        @Size(max = 150) String rue,
        @Size(max = 150) String complement,
        @Size(max = 80) String quartier,
        @Size(max = 80) String ville,
        @Size(max = 20) String codePostal,
        @Size(max = 80) String pays) {

    public static AdresseDto from(Adresse a) {
        return a == null ? null
                : new AdresseDto(a.getRue(), a.getComplement(), a.getQuartier(),
                a.getVille(), a.getCodePostal(), a.getPays());
    }

    public Adresse toEntity() {
        return new Adresse(rue, complement, quartier, ville, codePostal, pays);
    }
}
