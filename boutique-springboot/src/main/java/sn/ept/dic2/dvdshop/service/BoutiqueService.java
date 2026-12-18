package sn.ept.dic2.dvdshop.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.ept.dic2.dvdshop.dto.BoutiqueDto;
import sn.ept.dic2.dvdshop.dto.ChiffreAffairesDto;
import sn.ept.dic2.dvdshop.dto.ExemplaireDto;
import sn.ept.dic2.dvdshop.entity.Boutique;
import sn.ept.dic2.dvdshop.entity.Enseigne;
import sn.ept.dic2.dvdshop.repository.BoutiqueRepository;
import sn.ept.dic2.dvdshop.repository.EnseigneRepository;
import sn.ept.dic2.dvdshop.repository.ExemplaireRepository;
import sn.ept.dic2.dvdshop.repository.FilmRepository;
import sn.ept.dic2.dvdshop.repository.PaiementRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BoutiqueService {

    private final BoutiqueRepository boutiqueRepository;
    private final EnseigneRepository enseigneRepository;
    private final ExemplaireRepository exemplaireRepository;
    private final FilmRepository filmRepository;
    private final PaiementRepository paiementRepository;

    public List<BoutiqueDto.Reponse> lister() {
        return boutiqueRepository.findAll().stream().map(BoutiqueDto.Reponse::from).toList();
    }

    public BoutiqueDto.Reponse trouver(Long id) {
        return BoutiqueDto.Reponse.from(charger(id));
    }

    @Transactional
    public BoutiqueDto.Reponse creer(BoutiqueDto.Requete requete) {
        if (boutiqueRepository.existsByCode(requete.code())) {
            throw new RegleMetierException("Le code boutique " + requete.code() + " existe déjà");
        }
        Boutique boutique = new Boutique();
        appliquer(boutique, requete);
        return BoutiqueDto.Reponse.from(boutiqueRepository.save(boutique));
    }

    @Transactional
    public BoutiqueDto.Reponse modifier(Long id, BoutiqueDto.Requete requete) {
        Boutique boutique = charger(id);
        if (!boutique.getCode().equals(requete.code()) && boutiqueRepository.existsByCode(requete.code())) {
            throw new RegleMetierException("Le code boutique " + requete.code() + " existe déjà");
        }
        appliquer(boutique, requete);
        // Pas de save() : l'entité est "managed", le dirty checking génère l'UPDATE au commit
        return BoutiqueDto.Reponse.from(boutique);
    }

    @Transactional
    public void supprimer(Long id) {
        boutiqueRepository.delete(charger(id));
        // flush immédiat : une violation de FK (boutique avec stock ou employés) est
        // levée ici et traduite en HTTP 409 par GestionErreurs
        boutiqueRepository.flush();
    }

    /** Exemplaires disponibles d'un film dans une boutique (requête JPQL @Query). */
    public List<ExemplaireDto.Reponse> exemplairesDisponibles(Long boutiqueId, Long filmId) {
        charger(boutiqueId);
        if (!filmRepository.existsById(filmId)) {
            throw new RessourceIntrouvableException("Film", filmId);
        }
        return exemplaireRepository.findDisponibles(filmId, boutiqueId).stream()
                .map(ExemplaireDto.Reponse::from).toList();
    }

    public List<ChiffreAffairesDto> chiffreAffaires() {
        return paiementRepository.chiffreAffairesParBoutique();
    }

    private Boutique charger(Long id) {
        return boutiqueRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Boutique", id));
    }

    private void appliquer(Boutique boutique, BoutiqueDto.Requete requete) {
        Enseigne enseigne = enseigneRepository.findById(requete.enseigneId())
                .orElseThrow(() -> new RessourceIntrouvableException("Enseigne", requete.enseigneId()));
        boutique.setCode(requete.code());
        boutique.setNom(requete.nom());
        boutique.setTelephone(requete.telephone());
        boutique.setAdresse(requete.adresse() == null ? null : requete.adresse().toEntity());
        boutique.setEnseigne(enseigne);
        if (requete.active() != null) {
            boutique.setActive(requete.active());
        }
    }
}
