package sn.ept.dic2.dvdshop.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.ept.dic2.dvdshop.dto.FilmDto;
import sn.ept.dic2.dvdshop.entity.Film;
import sn.ept.dic2.dvdshop.entity.Langue;
import sn.ept.dic2.dvdshop.repository.ActeurRepository;
import sn.ept.dic2.dvdshop.repository.CategorieRepository;
import sn.ept.dic2.dvdshop.repository.FilmRepository;
import sn.ept.dic2.dvdshop.repository.LangueRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FilmService {

    private final FilmRepository filmRepository;
    private final LangueRepository langueRepository;
    private final ActeurRepository acteurRepository;
    private final CategorieRepository categorieRepository;

    /**
     * Liste le catalogue, filtré par titre (méthode dérivée) ou par catégorie
     * (@NamedQuery Film.findByCategorie).
     */
    public List<FilmDto.Reponse> lister(String titre, String categorie) {
        List<Film> films;
        if (categorie != null && !categorie.isBlank()) {
            films = filmRepository.findByCategorie(categorie);
        } else if (titre != null && !titre.isBlank()) {
            films = filmRepository.findByTitreContainingIgnoreCaseOrderByTitreAsc(titre);
        } else {
            films = filmRepository.findAll();
        }
        return films.stream().map(FilmDto.Reponse::from).toList();
    }

    public FilmDto.Reponse trouver(Long id) {
        return FilmDto.Reponse.from(charger(id));
    }

    @Transactional
    public FilmDto.Reponse creer(FilmDto.Requete requete) {
        Film film = new Film();
        appliquer(film, requete);
        return FilmDto.Reponse.from(filmRepository.save(film));
    }

    @Transactional
    public FilmDto.Reponse modifier(Long id, FilmDto.Requete requete) {
        Film film = charger(id);
        appliquer(film, requete);
        return FilmDto.Reponse.from(film);
    }

    @Transactional
    public void supprimer(Long id) {
        filmRepository.delete(charger(id));
        filmRepository.flush();
    }

    private Film charger(Long id) {
        return filmRepository.findById(id).orElseThrow(() -> new RessourceIntrouvableException("Film", id));
    }

    private Langue langue(Long id) {
        return langueRepository.findById(id).orElseThrow(() -> new RessourceIntrouvableException("Langue", id));
    }

    private void appliquer(Film film, FilmDto.Requete r) {
        film.setTitre(r.titre());
        film.setDescription(r.description());
        film.setAnneeSortie(r.anneeSortie());
        film.setDureeMinutes(r.dureeMinutes());
        film.setClassification(r.classification());
        film.setCoutRemplacement(r.coutRemplacement());
        film.setLangue(langue(r.langueId()));
        film.setLangueOriginale(r.langueOriginaleId() == null ? null : langue(r.langueOriginaleId()));

        film.getBonus().clear();
        if (r.bonus() != null) {
            film.getBonus().addAll(r.bonus());
        }

        // @ManyToMany : on remplace le contenu de la collection côté propriétaire (Film)
        if (r.acteurIds() != null) {
            film.getActeurs().clear();
            r.acteurIds().forEach(idActeur -> film.ajouterActeur(acteurRepository.findById(idActeur)
                    .orElseThrow(() -> new RessourceIntrouvableException("Acteur", idActeur))));
        }
        if (r.categorieIds() != null) {
            film.getCategories().clear();
            r.categorieIds().forEach(idCat -> film.ajouterCategorie(categorieRepository.findById(idCat)
                    .orElseThrow(() -> new RessourceIntrouvableException("Catégorie", idCat))));
        }
    }
}
