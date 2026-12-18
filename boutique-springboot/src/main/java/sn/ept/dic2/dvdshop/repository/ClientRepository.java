package sn.ept.dic2.dvdshop.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sn.ept.dic2.dvdshop.entity.Client;

import java.util.List;
import java.util.Optional;

public interface ClientRepository extends JpaRepository<Client, Long> {

    boolean existsByEmail(String email);

    boolean existsByNumeroCarte(String numeroCarte);

    Optional<Client> findByNumeroCarte(String numeroCarte);

    List<Client> findByEnseigneIdOrderByNomAscPrenomAsc(Long enseigneId);
}
