package sn.ept.dic2.dvdshop.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sn.ept.dic2.dvdshop.entity.Transfert;

import java.util.List;

public interface TransfertRepository extends JpaRepository<Transfert, Long> {

    List<Transfert> findByExemplaireIdOrderByDateTransfertDesc(Long exemplaireId);
}
