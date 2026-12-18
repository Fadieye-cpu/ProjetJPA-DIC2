package sn.ept.dic2.dvdshop.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sn.ept.dic2.dvdshop.entity.Langue;

import java.util.Optional;

public interface LangueRepository extends JpaRepository<Langue, Long> {

    Optional<Langue> findByCode(String code);
}
