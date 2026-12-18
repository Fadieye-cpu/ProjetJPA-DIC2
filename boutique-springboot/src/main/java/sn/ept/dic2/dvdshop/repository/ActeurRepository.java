package sn.ept.dic2.dvdshop.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sn.ept.dic2.dvdshop.entity.Acteur;

import java.util.List;

public interface ActeurRepository extends JpaRepository<Acteur, Long> {

    List<Acteur> findByNomIgnoreCaseOrderByPrenomAsc(String nom);
}
