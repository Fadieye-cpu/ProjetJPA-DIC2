package sn.ept.dic2.dvdshop.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sn.ept.dic2.dvdshop.entity.TarifFilm;
import sn.ept.dic2.dvdshop.entity.TarifFilmId;

import java.util.List;

public interface TarifFilmRepository extends JpaRepository<TarifFilm, TarifFilmId> {

    List<TarifFilm> findByBoutiqueId(Long boutiqueId);
}
