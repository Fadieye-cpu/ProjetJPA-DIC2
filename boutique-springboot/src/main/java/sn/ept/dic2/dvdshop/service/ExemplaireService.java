package sn.ept.dic2.dvdshop.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.ept.dic2.dvdshop.dto.ExemplaireDto;
import sn.ept.dic2.dvdshop.entity.Boutique;
import sn.ept.dic2.dvdshop.entity.Employe;
import sn.ept.dic2.dvdshop.entity.Exemplaire;
import sn.ept.dic2.dvdshop.entity.Transfert;
import sn.ept.dic2.dvdshop.repository.BoutiqueRepository;
import sn.ept.dic2.dvdshop.repository.EmployeRepository;
import sn.ept.dic2.dvdshop.repository.ExemplaireRepository;
import sn.ept.dic2.dvdshop.repository.LocationRepository;
import sn.ept.dic2.dvdshop.repository.TransfertRepository;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ExemplaireService {

    private final ExemplaireRepository exemplaireRepository;
    private final BoutiqueRepository boutiqueRepository;
    private final EmployeRepository employeRepository;
    private final LocationRepository locationRepository;
    private final TransfertRepository transfertRepository;

    public ExemplaireDto.Reponse trouver(Long id) {
        return ExemplaireDto.Reponse.from(charger(id));
    }

    /** Transfère un exemplaire vers une autre boutique de la même enseigne, avec historique. */
    @Transactional
    public ExemplaireDto.Reponse transferer(Long exemplaireId, ExemplaireDto.Transferer demande) {
        Exemplaire exemplaire = charger(exemplaireId);
        Boutique source = exemplaire.getBoutique();
        Boutique destination = boutiqueRepository.findById(demande.boutiqueDestinationId())
                .orElseThrow(() -> new RessourceIntrouvableException("Boutique", demande.boutiqueDestinationId()));

        if (source.getId().equals(destination.getId())) {
            throw new RegleMetierException("L'exemplaire est déjà dans la boutique " + destination.getNom());
        }
        if (!source.getEnseigne().getId().equals(destination.getEnseigne().getId())) {
            throw new RegleMetierException("Transfert impossible entre deux enseignes différentes");
        }
        if (locationRepository.existsByExemplaireIdAndDateRetourIsNull(exemplaireId)) {
            throw new RegleMetierException("L'exemplaire est en cours de location");
        }
        Employe employe = demande.employeId() == null ? null
                : employeRepository.findById(demande.employeId())
                .orElseThrow(() -> new RessourceIntrouvableException("Employé", demande.employeId()));

        Transfert transfert = new Transfert();
        transfert.setExemplaire(exemplaire);
        transfert.setBoutiqueSource(source);
        transfert.setBoutiqueDestination(destination);
        transfert.setEmploye(employe);
        transfert.setMotif(demande.motif());
        transfert.setDateTransfert(LocalDateTime.now());
        transfertRepository.save(transfert);

        exemplaire.setBoutique(destination);
        return ExemplaireDto.Reponse.from(exemplaire);
    }

    private Exemplaire charger(Long id) {
        return exemplaireRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Exemplaire", id));
    }
}
