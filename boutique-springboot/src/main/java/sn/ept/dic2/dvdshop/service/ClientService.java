package sn.ept.dic2.dvdshop.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.ept.dic2.dvdshop.dto.ClientDto;
import sn.ept.dic2.dvdshop.dto.LocationDto;
import sn.ept.dic2.dvdshop.entity.Client;
import sn.ept.dic2.dvdshop.entity.Enseigne;
import sn.ept.dic2.dvdshop.repository.ClientRepository;
import sn.ept.dic2.dvdshop.repository.EnseigneRepository;
import sn.ept.dic2.dvdshop.repository.LocationRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ClientService {

    private final ClientRepository clientRepository;
    private final EnseigneRepository enseigneRepository;
    private final LocationRepository locationRepository;

    public List<ClientDto.Reponse> lister() {
        return clientRepository.findAll().stream().map(ClientDto.Reponse::from).toList();
    }

    public ClientDto.Reponse trouver(Long id) {
        return ClientDto.Reponse.from(charger(id));
    }

    @Transactional
    public ClientDto.Reponse creer(ClientDto.Requete requete) {
        if (requete.email() != null && clientRepository.existsByEmail(requete.email())) {
            throw new RegleMetierException("Un client avec l'email " + requete.email() + " existe déjà");
        }
        Client client = new Client();
        client.setDateInscription(LocalDate.now());
        String carte = requete.numeroCarte() != null && !requete.numeroCarte().isBlank()
                ? requete.numeroCarte()
                : "CLI-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        if (clientRepository.existsByNumeroCarte(carte)) {
            throw new RegleMetierException("Le numéro de carte " + carte + " est déjà attribué");
        }
        client.setNumeroCarte(carte);
        appliquer(client, requete);
        return ClientDto.Reponse.from(clientRepository.save(client));
    }

    @Transactional
    public ClientDto.Reponse modifier(Long id, ClientDto.Requete requete) {
        Client client = charger(id);
        if (requete.email() != null && !Objects.equals(requete.email(), client.getEmail())
                && clientRepository.existsByEmail(requete.email())) {
            throw new RegleMetierException("Un client avec l'email " + requete.email() + " existe déjà");
        }
        appliquer(client, requete);
        return ClientDto.Reponse.from(client);
    }

    @Transactional
    public void supprimer(Long id) {
        clientRepository.delete(charger(id));
        clientRepository.flush();
    }

    public List<LocationDto.Reponse> locationsEnCours(Long clientId) {
        charger(clientId);
        return locationRepository.findByClientIdAndDateRetourIsNullOrderByDateRetourPrevueAsc(clientId)
                .stream().map(LocationDto.Reponse::from).toList();
    }

    private Client charger(Long id) {
        return clientRepository.findById(id).orElseThrow(() -> new RessourceIntrouvableException("Client", id));
    }

    private void appliquer(Client client, ClientDto.Requete r) {
        Enseigne enseigne = enseigneRepository.findById(r.enseigneId())
                .orElseThrow(() -> new RessourceIntrouvableException("Enseigne", r.enseigneId()));
        client.setPrenom(r.prenom());
        client.setNom(r.nom());
        client.setEmail(r.email());
        client.setTelephone(r.telephone());
        client.setAdresse(r.adresse() == null ? null : r.adresse().toEntity());
        client.setEnseigne(enseigne);
        if (r.actif() != null) {
            client.setActif(r.actif());
        }
    }
}
