package sn.ept.dic2.dvdshop.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sn.ept.dic2.dvdshop.entity.Boutique;

import java.util.List;

public interface BoutiqueRepository extends JpaRepository<Boutique, Long> {

    boolean existsByCode(String code);

    List<Boutique> findByEnseigneIdOrderByNomAsc(Long enseigneId);
}
