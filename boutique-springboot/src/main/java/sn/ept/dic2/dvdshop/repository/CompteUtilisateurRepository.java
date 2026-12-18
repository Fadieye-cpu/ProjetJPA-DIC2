package sn.ept.dic2.dvdshop.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sn.ept.dic2.dvdshop.entity.CompteUtilisateur;

import java.util.Optional;

public interface CompteUtilisateurRepository extends JpaRepository<CompteUtilisateur, Long> {

    Optional<CompteUtilisateur> findByLogin(String login);
}
