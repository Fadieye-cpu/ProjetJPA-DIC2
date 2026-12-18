package sn.ept.dic2.dvdshop.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sn.ept.dic2.dvdshop.entity.Enseigne;

import java.util.Optional;

public interface EnseigneRepository extends JpaRepository<Enseigne, Long> {

    Optional<Enseigne> findByNom(String nom);
}
