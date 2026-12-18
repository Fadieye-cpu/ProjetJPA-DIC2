package sn.ept.dic2.dvdshop.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import sn.ept.dic2.dvdshop.dto.LocationDto;
import sn.ept.dic2.dvdshop.entity.*;
import sn.ept.dic2.dvdshop.repository.*;
import sn.ept.dic2.dvdshop.service.LocationService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Insère un jeu de données de démonstration au démarrage, UNIQUEMENT si les tables
 * principales sont vides (rien n'est fait au 2e démarrage ni si des données existent).
 * Toutes les données sont fictives.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DonneesDemo implements CommandLineRunner {

    private final EnseigneRepository enseigneRepository;
    private final BoutiqueRepository boutiqueRepository;
    private final LangueRepository langueRepository;
    private final CategorieRepository categorieRepository;
    private final ActeurRepository acteurRepository;
    private final FilmRepository filmRepository;
    private final TarifFilmRepository tarifFilmRepository;
    private final ExemplaireRepository exemplaireRepository;
    private final EmployeRepository employeRepository;
    private final ClientRepository clientRepository;
    private final LocationService locationService;

    @Override
    @Transactional
    public void run(String... args) {
        if (enseigneRepository.count() > 0 || boutiqueRepository.count() > 0
                || filmRepository.count() > 0 || clientRepository.count() > 0) {
            log.info("Données déjà présentes dans dvdshop : pas d'insertion de démo.");
            return;
        }
        log.info("Base dvdshop vide : insertion des données de démonstration…");

        // ----- Enseigne et boutiques -----
        Enseigne enseigne = new Enseigne("CinéTeranga", "Propriétaire de démonstration");
        enseigne.setNinea("000000000");
        enseigne.setAdresseSiege(new Adresse("Avenue Léopold Sédar Senghor", null, "Escale", "Thiès", null, "Sénégal"));
        enseigneRepository.save(enseigne);

        Boutique thies = new Boutique("TH-01", "CinéTeranga Thiès Centre",
                new Adresse("Rue de la Gare", null, "Escale", "Thiès", null, "Sénégal"), enseigne);
        thies.setTelephone("+221 33 000 00 01");
        Boutique dakar = new Boutique("DK-01", "CinéTeranga Dakar Plateau",
                new Adresse("Rue Mohamed V", null, "Plateau", "Dakar", null, "Sénégal"), enseigne);
        dakar.setTelephone("+221 33 000 00 02");
        boutiqueRepository.saveAll(List.of(thies, dakar));

        // ----- Référentiels -----
        Langue francais = langueRepository.save(new Langue("fr", "Français"));
        Langue anglais = langueRepository.save(new Langue("en", "Anglais"));
        Langue wolof = langueRepository.save(new Langue("wo", "Wolof"));

        Categorie drame = categorieRepository.save(new Categorie("Drame"));
        Categorie comedie = categorieRepository.save(new Categorie("Comédie"));
        Categorie action = categorieRepository.save(new Categorie("Action"));
        Categorie animation = categorieRepository.save(new Categorie("Animation"));

        Acteur a1 = acteurRepository.save(new Acteur("Awa", "Diop"));
        Acteur a2 = acteurRepository.save(new Acteur("Moussa", "Fall"));
        Acteur a3 = acteurRepository.save(new Acteur("Fatou", "Sarr"));
        Acteur a4 = acteurRepository.save(new Acteur("John", "Miller"));

        // ----- Films (catalogue commun, titres fictifs) -----
        List<Film> films = new ArrayList<>();
        films.add(film("Le Baobab de Minuit", 2019, 104, Classification.PG, wolof, francais,
                List.of(a1, a2), List.of(drame), Bonus.BANDE_ANNONCE, Bonus.COULISSES));
        films.add(film("Sabar Express", 2021, 95, Classification.PG_13, francais, null,
                List.of(a2, a3), List.of(comedie, action), Bonus.BANDE_ANNONCE));
        films.add(film("La Dernière Pirogue", 2017, 118, Classification.R, francais, null,
                List.of(a1, a3), List.of(drame), Bonus.COMMENTAIRES, Bonus.SCENES_COUPEES));
        films.add(film("Code Teranga", 2023, 110, Classification.PG_13, anglais, null,
                List.of(a3, a4), List.of(action), Bonus.BANDE_ANNONCE));
        films.add(film("Petit Lion de Ngor", 2020, 82, Classification.G, francais, null,
                List.of(a2), List.of(animation, comedie)));
        filmRepository.saveAll(films);

        // ----- Tarifs PAR BOUTIQUE (en FCFA) : Dakar est plus chère que Thiès -----
        for (Film f : films) {
            tarifFilmRepository.save(new TarifFilm(thies, f, new BigDecimal("1000.00"), 3, new BigDecimal("300.00")));
            tarifFilmRepository.save(new TarifFilm(dakar, f, new BigDecimal("1500.00"), 2, new BigDecimal("500.00")));
        }

        // ----- Exemplaires : 2 par film à Thiès, 1 par film à Dakar -----
        List<Exemplaire> exemplaires = new ArrayList<>();
        for (int i = 0; i < films.size(); i++) {
            Film f = films.get(i);
            exemplaires.add(new Exemplaire("TH01-F" + (i + 1) + "-1", f, thies));
            exemplaires.add(new Exemplaire("TH01-F" + (i + 1) + "-2", f, thies));
            exemplaires.add(new Exemplaire("DK01-F" + (i + 1) + "-1", f, dakar));
        }
        exemplaireRepository.saveAll(exemplaires);

        // ----- Employés (un gérant + un vendeur par boutique) -----
        Employe gerantThies = employe("Modou", "Ndiaye", "EMP-001", RoleEmploye.GERANT, thies);
        Employe vendeurThies = employe("Aminata", "Ba", "EMP-002", RoleEmploye.VENDEUR, thies);
        Employe gerantDakar = employe("Cheikh", "Sy", "EMP-003", RoleEmploye.GERANT, dakar);
        employeRepository.saveAll(List.of(gerantThies, vendeurThies, gerantDakar));

        // ----- Clients inscrits au niveau de l'enseigne -----
        Client c1 = client("Mariama", "Gueye", "mariama.gueye@example.com", "CLI-0001", enseigne, "Thiès");
        Client c2 = client("Ousmane", "Kane", "ousmane.kane@example.com", "CLI-0002", enseigne, "Dakar");
        Client c3 = client("Khady", "Faye", "khady.faye@example.com", "CLI-0003", enseigne, "Thiès");
        clientRepository.saveAll(List.of(c1, c2, c3));

        // ----- Quelques locations, via le service (mêmes règles que l'API) -----
        // c2, inscrit à l'enseigne, loue à Thiès puis à Dakar : un seul compte client
        locationService.louer(new LocationDto.Louer(exemplaires.get(0).getId(), c1.getId(),
                vendeurThies.getId(), ModePaiement.WAVE));
        LocationDto.Reponse rendue = locationService.louer(new LocationDto.Louer(exemplaires.get(3).getId(),
                c2.getId(), gerantThies.getId(), ModePaiement.ESPECES));
        locationService.retourner(rendue.id(), null);
        locationService.louer(new LocationDto.Louer(exemplaires.get(2).getId(), c2.getId(),
                gerantDakar.getId(), ModePaiement.ORANGE_MONEY));

        log.info("Démo insérée : 1 enseigne, 2 boutiques, {} films, {} exemplaires, 3 employés, 3 clients, 3 locations.",
                films.size(), exemplaires.size());
    }

    private Film film(String titre, int annee, int duree, Classification classification, Langue langue,
                      Langue langueOriginale, List<Acteur> acteurs, List<Categorie> categories, Bonus... bonus) {
        Film f = new Film();
        f.setTitre(titre);
        f.setDescription("Film de démonstration : " + titre);
        f.setAnneeSortie(annee);
        f.setDureeMinutes(duree);
        f.setClassification(classification);
        f.setCoutRemplacement(new BigDecimal("10000.00"));
        f.setLangue(langue);
        f.setLangueOriginale(langueOriginale);
        f.getBonus().addAll(List.of(bonus));
        acteurs.forEach(f::ajouterActeur);
        categories.forEach(f::ajouterCategorie);
        return f;
    }

    private Employe employe(String prenom, String nom, String matricule, RoleEmploye role, Boutique boutique) {
        Employe e = new Employe();
        e.setPrenom(prenom);
        e.setNom(nom);
        e.setEmail(prenom.toLowerCase() + "." + nom.toLowerCase() + "@cineteranga.example");
        e.setMatricule(matricule);
        e.setRole(role);
        e.setDateEmbauche(LocalDate.now().minusYears(1));
        e.setBoutique(boutique);
        e.setAdresse(new Adresse(null, null, null, boutique.getAdresse().getVille(), null, "Sénégal"));
        // Mot de passe aléatoire hashé en BCrypt (aucun mot de passe en clair dans le code ;
        // il n'y a pas encore d'écran de connexion, on le réinitialisera à ce moment-là)
        String hash = new BCryptPasswordEncoder().encode(UUID.randomUUID().toString());
        e.setCompte(new CompteUtilisateur(matricule.toLowerCase(), hash));
        return e;
    }

    private Client client(String prenom, String nom, String email, String carte, Enseigne enseigne, String ville) {
        Client c = new Client();
        c.setPrenom(prenom);
        c.setNom(nom);
        c.setEmail(email);
        c.setNumeroCarte(carte);
        c.setDateInscription(LocalDate.now());
        c.setEnseigne(enseigne);
        c.setAdresse(new Adresse(null, null, null, ville, null, "Sénégal"));
        return c;
    }
}
