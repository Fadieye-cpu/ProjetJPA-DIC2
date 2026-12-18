package sn.ept.dic2.dvdshop.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import sn.ept.dic2.dvdshop.entity.Film;

import java.util.List;

public interface FilmRepository extends JpaRepository<Film, Long> {

    /** Méthode dérivée : Spring Data génère la requête à partir du nom. */
    List<Film> findByTitreContainingIgnoreCaseOrderByTitreAsc(String titre);

    /**
     * Exécute la @NamedQuery "Film.findByCategorie" déclarée sur l'entité Film
     * (Spring Data la trouve par convention NomEntite.nomMethode).
     */
    List<Film> findByCategorie(@Param("nom") String nom);
}
