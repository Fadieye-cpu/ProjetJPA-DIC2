package sn.ept.dic2.dvdshop.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import sn.ept.dic2.dvdshop.dto.FilmDto;
import sn.ept.dic2.dvdshop.service.FilmService;

import java.util.List;

@RestController
@RequestMapping("/api/films")
@RequiredArgsConstructor
public class FilmController {

    private final FilmService filmService;

    /** GET /api/films, /api/films?titre=sabar, /api/films?categorie=Drame */
    @GetMapping
    public List<FilmDto.Reponse> lister(@RequestParam(required = false) String titre,
                                        @RequestParam(required = false) String categorie) {
        return filmService.lister(titre, categorie);
    }

    @GetMapping("/{id}")
    public FilmDto.Reponse trouver(@PathVariable Long id) {
        return filmService.trouver(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FilmDto.Reponse creer(@Valid @RequestBody FilmDto.Requete requete) {
        return filmService.creer(requete);
    }

    @PutMapping("/{id}")
    public FilmDto.Reponse modifier(@PathVariable Long id, @Valid @RequestBody FilmDto.Requete requete) {
        return filmService.modifier(id, requete);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        filmService.supprimer(id);
    }
}
