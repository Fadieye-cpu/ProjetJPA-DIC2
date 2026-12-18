package sn.ept.dic2.dvdshop.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import sn.ept.dic2.dvdshop.dto.LocationDto;
import sn.ept.dic2.dvdshop.service.LocationService;

@RestController
@RequestMapping("/api/locations")
@RequiredArgsConstructor
public class LocationController {

    private final LocationService locationService;

    @GetMapping("/{id}")
    public LocationDto.Reponse trouver(@PathVariable Long id) {
        return locationService.trouver(id);
    }

    /** Louer un exemplaire : crée la location et le paiement correspondant. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LocationDto.Reponse louer(@Valid @RequestBody LocationDto.Louer demande) {
        return locationService.louer(demande);
    }

    /** Retourner un exemplaire : clôt la location et facture une éventuelle pénalité. */
    @PutMapping("/{id}/retour")
    public LocationDto.Reponse retourner(@PathVariable Long id,
                                         @RequestBody(required = false) LocationDto.Retourner demande) {
        return locationService.retourner(id, demande);
    }
}
