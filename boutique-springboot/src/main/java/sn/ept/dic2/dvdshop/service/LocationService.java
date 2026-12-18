package sn.ept.dic2.dvdshop.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.ept.dic2.dvdshop.dto.LocationDto;
import sn.ept.dic2.dvdshop.entity.Boutique;
import sn.ept.dic2.dvdshop.entity.Client;
import sn.ept.dic2.dvdshop.entity.Employe;
import sn.ept.dic2.dvdshop.entity.Exemplaire;
import sn.ept.dic2.dvdshop.entity.Location;
import sn.ept.dic2.dvdshop.entity.ModePaiement;
import sn.ept.dic2.dvdshop.entity.Paiement;
import sn.ept.dic2.dvdshop.entity.TarifFilm;
import sn.ept.dic2.dvdshop.entity.TarifFilmId;
import sn.ept.dic2.dvdshop.entity.TypePaiement;
import sn.ept.dic2.dvdshop.repository.ClientRepository;
import sn.ept.dic2.dvdshop.repository.EmployeRepository;
import sn.ept.dic2.dvdshop.repository.ExemplaireRepository;
import sn.ept.dic2.dvdshop.repository.LocationRepository;
import sn.ept.dic2.dvdshop.repository.PaiementRepository;
import sn.ept.dic2.dvdshop.repository.TarifFilmRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Règles de location / retour. Elles remplacent la logique de l'ancien modèle
 * (fonction inventory_in_stock, procédures film_in_stock…) et sont exécutées
 * dans UNE transaction : tout ou rien.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LocationService {

    private final LocationRepository locationRepository;
    private final ExemplaireRepository exemplaireRepository;
    private final ClientRepository clientRepository;
    private final EmployeRepository employeRepository;
    private final TarifFilmRepository tarifFilmRepository;
    private final PaiementRepository paiementRepository;

    public LocationDto.Reponse trouver(Long id) {
        return LocationDto.Reponse.from(charger(id));
    }

    public List<LocationDto.Reponse> enRetard(Long boutiqueId) {
        return locationRepository.findEnRetard(boutiqueId, LocalDateTime.now()).stream()
                .map(LocationDto.Reponse::from).toList();
    }

    @Transactional
    public LocationDto.Reponse louer(LocationDto.Louer demande) {
        Exemplaire exemplaire = exemplaireRepository.findById(demande.exemplaireId())
                .orElseThrow(() -> new RessourceIntrouvableException("Exemplaire", demande.exemplaireId()));
        Client client = clientRepository.findById(demande.clientId())
                .orElseThrow(() -> new RessourceIntrouvableException("Client", demande.clientId()));
        Boutique boutique = exemplaire.getBoutique();

        // 1. L'exemplaire doit être louable et non déjà loué
        if (!exemplaire.getEtat().estLouable()) {
            throw new RegleMetierException("L'exemplaire " + exemplaire.getCodeBarre()
                    + " n'est pas louable (état " + exemplaire.getEtat() + ")");
        }
        if (locationRepository.existsByExemplaireIdAndDateRetourIsNull(exemplaire.getId())) {
            throw new RegleMetierException("L'exemplaire " + exemplaire.getCodeBarre() + " est déjà loué");
        }
        // 2. Le client doit être actif et inscrit dans l'enseigne de la boutique
        if (!client.isActif()) {
            throw new RegleMetierException("Le client " + client.getNomComplet() + " est désactivé");
        }
        if (!client.getEnseigne().getId().equals(boutique.getEnseigne().getId())) {
            throw new RegleMetierException("Le client n'est pas inscrit dans l'enseigne de cette boutique");
        }
        // 3. Le film doit avoir un tarif dans cette boutique
        TarifFilm tarif = tarifFilmRepository
                .findById(new TarifFilmId(boutique.getId(), exemplaire.getFilm().getId()))
                .orElseThrow(() -> new RegleMetierException("Aucun tarif pour le film "
                        + exemplaire.getFilm().getTitre() + " dans la boutique " + boutique.getNom()));
        Employe employe = employeDeLaBoutique(demande.employeId(), boutique);

        LocalDateTime maintenant = LocalDateTime.now();
        Location location = new Location();
        location.setExemplaire(exemplaire);
        location.setClient(client);
        location.setBoutique(boutique);
        location.setEmploye(employe);
        location.setDateLocation(maintenant);
        location.setDateRetourPrevue(maintenant.plusDays(tarif.getDureeLocationJours()));
        location.setPrixLocation(tarif.getPrixLocation());                 // prix figé
        location.setPenaliteRetardParJour(tarif.getPenaliteRetardParJour());
        locationRepository.save(location);

        // Modifie l'exemplaire -> incrémente @Version -> protège contre une double location
        exemplaire.setNombreLocations(exemplaire.getNombreLocations() + 1);

        enregistrerPaiement(location, tarif.getPrixLocation(), TypePaiement.LOCATION, demande.mode(), employe);
        return LocationDto.Reponse.from(location);
    }

    @Transactional
    public LocationDto.Reponse retourner(Long locationId, LocationDto.Retourner demande) {
        Location location = charger(locationId);
        if (!location.estEnCours()) {
            throw new RegleMetierException("La location " + locationId + " est déjà clôturée");
        }
        LocalDateTime maintenant = LocalDateTime.now();
        location.setDateRetour(maintenant);

        long joursRetard = Math.max(0, ChronoUnit.DAYS.between(
                location.getDateRetourPrevue().toLocalDate(), maintenant.toLocalDate()));
        BigDecimal penalite = location.getPenaliteRetardParJour().multiply(BigDecimal.valueOf(joursRetard));
        location.setPenalite(penalite);

        if (penalite.signum() > 0) {
            Employe employe = demande == null ? null
                    : employeDeLaBoutique(demande.employeId(), location.getBoutique());
            enregistrerPaiement(location, penalite, TypePaiement.PENALITE_RETARD,
                    demande == null ? null : demande.mode(), employe);
        }
        return LocationDto.Reponse.from(location);
    }

    private Location charger(Long id) {
        return locationRepository.findById(id).orElseThrow(() -> new RessourceIntrouvableException("Location", id));
    }

    private Employe employeDeLaBoutique(Long employeId, Boutique boutique) {
        if (employeId == null) {
            return null;
        }
        Employe employe = employeRepository.findById(employeId)
                .orElseThrow(() -> new RessourceIntrouvableException("Employé", employeId));
        if (!employe.getBoutique().getId().equals(boutique.getId())) {
            throw new RegleMetierException("L'employé " + employe.getNomComplet()
                    + " n'appartient pas à la boutique " + boutique.getNom());
        }
        return employe;
    }

    private void enregistrerPaiement(Location location, BigDecimal montant, TypePaiement type,
                                     ModePaiement mode, Employe employe) {
        Paiement paiement = new Paiement();
        paiement.setLocation(location);
        paiement.setClient(location.getClient());
        paiement.setBoutique(location.getBoutique());
        paiement.setEmploye(employe);
        paiement.setMontant(montant);
        paiement.setType(type);
        paiement.setMode(mode == null ? ModePaiement.ESPECES : mode);
        paiement.setDatePaiement(LocalDateTime.now());
        paiementRepository.save(paiement);
    }
}
