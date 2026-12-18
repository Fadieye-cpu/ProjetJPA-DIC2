package sn.ept.dic2.dvdshop.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import sn.ept.dic2.dvdshop.entity.EtatExemplaire;
import sn.ept.dic2.dvdshop.entity.Exemplaire;

import java.util.Collection;
import java.util.List;

public interface ExemplaireRepository extends JpaRepository<Exemplaire, Long> {

    boolean existsByCodeBarre(String codeBarre);

    List<Exemplaire> findByBoutiqueIdAndFilmId(Long boutiqueId, Long filmId);

    /**
     * Exemplaires disponibles d'un film dans une boutique : en bon état et sans
     * location en cours. Remplace la fonction stock.inventory_in_stock et les
     * procédures film_in_stock / film_not_in_stock de l'ancien modèle.
     */
    @Query("""
            SELECT e FROM Exemplaire e
            WHERE e.film.id = :filmId
              AND e.boutique.id = :boutiqueId
              AND e.etat IN :etats
              AND NOT EXISTS (
                    SELECT l FROM Location l
                    WHERE l.exemplaire = e AND l.dateRetour IS NULL)
            ORDER BY e.codeBarre
            """)
    List<Exemplaire> findDisponibles(@Param("filmId") Long filmId,
                                     @Param("boutiqueId") Long boutiqueId,
                                     @Param("etats") Collection<EtatExemplaire> etats);

    default List<Exemplaire> findDisponibles(Long filmId, Long boutiqueId) {
        return findDisponibles(filmId, boutiqueId, EtatExemplaire.louables());
    }
}
