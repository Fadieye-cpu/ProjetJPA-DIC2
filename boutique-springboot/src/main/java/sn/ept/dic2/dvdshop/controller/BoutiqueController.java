package sn.ept.dic2.dvdshop.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import sn.ept.dic2.dvdshop.dto.BoutiqueDto;
import sn.ept.dic2.dvdshop.dto.ChiffreAffairesDto;
import sn.ept.dic2.dvdshop.dto.ExemplaireDto;
import sn.ept.dic2.dvdshop.dto.LocationDto;
import sn.ept.dic2.dvdshop.service.BoutiqueService;
import sn.ept.dic2.dvdshop.service.LocationService;

import java.util.List;

@RestController
@RequestMapping("/api/boutiques")
@RequiredArgsConstructor
public class BoutiqueController {

    private final BoutiqueService boutiqueService;
    private final LocationService locationService;

    @GetMapping
    public List<BoutiqueDto.Reponse> lister() {
        return boutiqueService.lister();
    }

    @GetMapping("/{id}")
    public BoutiqueDto.Reponse trouver(@PathVariable Long id) {
        return boutiqueService.trouver(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BoutiqueDto.Reponse creer(@Valid @RequestBody BoutiqueDto.Requete requete) {
        return boutiqueService.creer(requete);
    }

    @PutMapping("/{id}")
    public BoutiqueDto.Reponse modifier(@PathVariable Long id, @Valid @RequestBody BoutiqueDto.Requete requete) {
        return boutiqueService.modifier(id, requete);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        boutiqueService.supprimer(id);
    }

    /** Exemplaires disponibles d'un film dans la boutique */
    @GetMapping("/{id}/films/{filmId}/exemplaires-disponibles")
    public List<ExemplaireDto.Reponse> exemplairesDisponibles(@PathVariable Long id, @PathVariable Long filmId) {
        return boutiqueService.exemplairesDisponibles(id, filmId);
    }

    /** Locations non rendues après la date prévue */
    @GetMapping("/{id}/locations-en-retard")
    public List<LocationDto.Reponse> locationsEnRetard(@PathVariable Long id) {
        return locationService.enRetard(id);
    }

    /** Chiffre d'affaires de toutes les boutiques */
    @GetMapping("/chiffre-affaires")
    public List<ChiffreAffairesDto> chiffreAffaires() {
        return boutiqueService.chiffreAffaires();
    }
}
