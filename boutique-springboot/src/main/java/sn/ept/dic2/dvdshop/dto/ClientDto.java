package sn.ept.dic2.dvdshop.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import sn.ept.dic2.dvdshop.entity.Client;

import java.time.LocalDate;

/** DTO d'entrée (POST/PUT) et de sortie pour un client. */
public final class ClientDto {

    private ClientDto() {
    }

    /** numeroCarte facultatif à la création : généré s'il est absent. */
    public record Requete(
            @NotBlank @Size(max = 60) String prenom,
            @NotBlank @Size(max = 60) String nom,
            @Email @Size(max = 120) String email,
            @Size(max = 30) String telephone,
            @Valid AdresseDto adresse,
            @NotNull Long enseigneId,
            @Size(max = 30) String numeroCarte,
            Boolean actif) {
    }

    public record Reponse(
            Long id,
            String prenom,
            String nom,
            String email,
            String telephone,
            AdresseDto adresse,
            String numeroCarte,
            LocalDate dateInscription,
            boolean actif,
            Long enseigneId,
            String enseigneNom) {

        public static Reponse from(Client c) {
            return new Reponse(c.getId(), c.getPrenom(), c.getNom(), c.getEmail(), c.getTelephone(),
                    AdresseDto.from(c.getAdresse()), c.getNumeroCarte(), c.getDateInscription(),
                    c.isActif(), c.getEnseigne().getId(), c.getEnseigne().getNom());
        }
    }
}
