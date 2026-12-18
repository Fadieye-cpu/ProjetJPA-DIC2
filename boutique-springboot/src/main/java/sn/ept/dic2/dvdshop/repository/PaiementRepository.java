package sn.ept.dic2.dvdshop.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import sn.ept.dic2.dvdshop.dto.ChiffreAffairesDto;
import sn.ept.dic2.dvdshop.entity.Paiement;

import java.util.List;

public interface PaiementRepository extends JpaRepository<Paiement, Long> {

    List<Paiement> findByLocationId(Long locationId);

    /**
     * Chiffre d'affaires par boutique (remplace la vue boutique.sales_by_store).
     * LEFT JOIN : les boutiques sans paiement apparaissent avec un total à 0.
     * "SELECT new ..." : projection directe dans un DTO, sans charger d'entités.
     */
    @Query("""
            SELECT new sn.ept.dic2.dvdshop.dto.ChiffreAffairesDto(
                       b.id, b.nom, COUNT(p.id), SUM(p.montant))
            FROM Boutique b
            LEFT JOIN Paiement p ON p.boutique = b
            GROUP BY b.id, b.nom
            ORDER BY SUM(p.montant) DESC
            """)
    List<ChiffreAffairesDto> chiffreAffairesParBoutique();
}
