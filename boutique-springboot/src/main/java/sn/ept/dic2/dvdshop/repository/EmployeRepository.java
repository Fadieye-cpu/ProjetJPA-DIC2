package sn.ept.dic2.dvdshop.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sn.ept.dic2.dvdshop.entity.Employe;

import java.util.List;

public interface EmployeRepository extends JpaRepository<Employe, Long> {

    List<Employe> findByBoutiqueIdOrderByNomAsc(Long boutiqueId);

    boolean existsByMatricule(String matricule);
}
