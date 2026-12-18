package sn.ept.dic2.dvdshop.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import sn.ept.dic2.dvdshop.entity.Location;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface LocationRepository extends JpaRepository<Location, Long> {

    /** Un exemplaire a-t-il une location en cours ? */
    boolean existsByExemplaireIdAndDateRetourIsNull(Long exemplaireId);

    /** Location en cours d'un exemplaire (remplace stock.inventory_held_by_customer). */
    Optional<Location> findByExemplaireIdAndDateRetourIsNull(Long exemplaireId);

    List<Location> findByClientIdAndDateRetourIsNullOrderByDateRetourPrevueAsc(Long clientId);

    /** Locations en retard d'une boutique (non rendues après la date prévue). */
    @Query("""
            SELECT l FROM Location l
            JOIN FETCH l.client
            JOIN FETCH l.exemplaire ex
            JOIN FETCH ex.film
            WHERE l.boutique.id = :boutiqueId
              AND l.dateRetour IS NULL
              AND l.dateRetourPrevue < :maintenant
            ORDER BY l.dateRetourPrevue
            """)
    List<Location> findEnRetard(@Param("boutiqueId") Long boutiqueId,
                                @Param("maintenant") LocalDateTime maintenant);
}
