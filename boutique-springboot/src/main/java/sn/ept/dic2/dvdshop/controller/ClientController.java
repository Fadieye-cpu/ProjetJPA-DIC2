package sn.ept.dic2.dvdshop.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import sn.ept.dic2.dvdshop.dto.ClientDto;
import sn.ept.dic2.dvdshop.dto.LocationDto;
import sn.ept.dic2.dvdshop.service.ClientService;

import java.util.List;

@RestController
@RequestMapping("/api/clients")
@RequiredArgsConstructor
public class ClientController {

    private final ClientService clientService;

    @GetMapping
    public List<ClientDto.Reponse> lister() {
        return clientService.lister();
    }

    @GetMapping("/{id}")
    public ClientDto.Reponse trouver(@PathVariable Long id) {
        return clientService.trouver(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClientDto.Reponse creer(@Valid @RequestBody ClientDto.Requete requete) {
        return clientService.creer(requete);
    }

    @PutMapping("/{id}")
    public ClientDto.Reponse modifier(@PathVariable Long id, @Valid @RequestBody ClientDto.Requete requete) {
        return clientService.modifier(id, requete);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        clientService.supprimer(id);
    }

    @GetMapping("/{id}/locations-en-cours")
    public List<LocationDto.Reponse> locationsEnCours(@PathVariable Long id) {
        return clientService.locationsEnCours(id);
    }
}
