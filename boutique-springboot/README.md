# boutique-springboot — Partie II (multi-boutiques)

Projet DIC2 (École Polytechnique de Thiès), Partie II : *« Le propriétaire veut gérer
d'autres boutiques avec le même SGBD en utilisant Spring Boot et Angular. »*

* **II-1** : limites du modèle Sakila existant → [`docs/limites.md`](docs/limites.md)
* **II-2** : nouveau modèle multi-boutiques et son mapping JPA → [`docs/modele.md`](docs/modele.md)
  et le package `sn.ept.dic2.dvdshop.entity`
* **II-3** : génération automatique du schéma `dvdshop` par Hibernate (`ddl-auto=update`)
* **II-4** : diagramme du schéma généré avec MySQL Workbench (voir la dernière section)

L'application est une API REST (Spring Boot 3.5, Java 17, Spring Data JPA / Hibernate 6,
MySQL), destinée à un futur front Angular (CORS ouvert pour `http://localhost:4200`).

> Elle travaille **uniquement** dans un nouveau schéma `dvdshop`. Les schémas `client`,
> `boutique` et `stock` de la Partie I ne sont ni lus ni modifiés.

---

## Prérequis

| Outil | Version |
|---|---|
| JDK | 17 ou plus récent (`java -version`) |
| MySQL | 8.x, en local sur le port 3306, avec le compte `root` |
| Maven | **inutile** : le projet contient le Maven Wrapper (`mvnw.cmd` / `mvnw`), qui télécharge Maven 3.9.16 au premier lancement |

---

## Structure

```
boutique-springboot/
├── mvnw, mvnw.cmd, .mvn/wrapper/      Maven Wrapper
├── pom.xml
├── docs/limites.md, docs/modele.md
└── src/main/
    ├── resources/application.properties
    └── java/sn/ept/dic2/dvdshop/
        ├── entity/       entités JPA (Personne/Client/Employe, Boutique, Film, TarifFilm…)
        ├── repository/   interfaces Spring Data (méthodes dérivées, @Query, @NamedQuery)
        ├── service/      règles métier transactionnelles (location, retour, transfert…)
        ├── controller/   API REST + gestion des erreurs (ProblemDetail)
        ├── dto/          objets échangés en JSON (jamais les entités directement)
        └── config/       CORS + données de démonstration
```

---

## Lancement (Windows PowerShell)

Le mot de passe MySQL n'est écrit dans **aucun fichier** : `application.properties` lit
la variable d'environnement `DB_PASSWORD`.

```powershell
cd C:\Users\HP\Desktop\ProjetJPA\boutique-springboot

# Saisie masquée du mot de passe, valable seulement pour cette fenêtre PowerShell
$s = Read-Host "Mot de passe MySQL root" -AsSecureString
$env:DB_PASSWORD = [System.Net.NetworkCredential]::new("", $s).Password

.\mvnw.cmd spring-boot:run
```

Variante plus courte (le mot de passe reste alors dans l'historique PowerShell) :
`$env:DB_PASSWORD = "votre_mot_de_passe"`.

Pour compiler seulement : `.\mvnw.cmd compile`. Pour arrêter l'application : `Ctrl+C`.

### Ce que l'on doit voir dans les logs (II-3)

Au **premier** lancement :

1. Connexion au schéma `dvdshop`, créé au besoin grâce à `createDatabaseIfNotExist=true` :
   ```
   HikariPool-1 - Added connection com.mysql.cj.jdbc.ConnectionImpl@...
   HikariPool-1 - Start completed.
   ```
2. Les **`create table`** générés par Hibernate à partir des entités (18 tables), affichés
   grâce à `show-sql` et `format_sql`, par exemple :
   ```
   Hibernate:
       create table personne (
           actif bit not null,
           date_creation datetime(6) not null,
           date_modification datetime(6) not null,
           id bigint not null auto_increment,
           ...
           primary key (id)
       ) engine=InnoDB
   Hibernate:
       create table client (
           date_inscription date not null,
           enseigne_id bigint not null,
           personne_id bigint not null,
           numero_carte varchar(30) not null,
           primary key (personne_id)
       ) engine=InnoDB
   Hibernate:
       create table tarif_film (
           ...
           boutique_id bigint not null,
           film_id bigint not null,
           primary key (boutique_id, film_id)
       ) engine=InnoDB
   ```
   Tables attendues : `acteur`, `boutique`, `categorie`, `client`, `compte_utilisateur`,
   `employe`, `enseigne`, `exemplaire`, `film`, `film_acteur`, `film_bonus`,
   `film_categorie`, `langue`, `location`, `paiement`, `personne`, `tarif_film`, `transfert`.
3. Puis les clés étrangères : `alter table ... add constraint FK... foreign key (...) references ...`.
   Les contraintes d'unicité apparaissent, selon le cas, comme `unique` dans la colonne
   ou comme `alter table ... add constraint UK... unique (...)`.
4. `Started BoutiqueSpringbootApplication in X seconds`.
5. Les données de démo :
   `Base dvdshop vide : insertion des données de démonstration…`, une série de
   `insert into ...`, puis
   `Démo insérée : 1 enseigne, 2 boutiques, 5 films, 15 exemplaires, 3 employés, 3 clients, 3 locations.`

Aux lancements **suivants**, il n'y a plus de `create table` (`update` ne recrée rien et
n'ajoute que les colonnes manquantes). Les logs affichent alors
`Données déjà présentes dans dvdshop : pas d'insertion de démo.`

Vérification dans MySQL :

```sql
SHOW TABLES FROM dvdshop;            -- 18 tables
SELECT * FROM dvdshop.tarif_film;    -- 10 tarifs (5 films x 2 boutiques)
```

---

## Endpoints REST

Base : `http://localhost:8080/api`. Les erreurs sont renvoyées au format JSON
`ProblemDetail` : **400** données invalides, **404** introuvable, **409** règle métier
ou contrainte violée.

### Boutiques

| Méthode | URL | Description |
|---|---|---|
| GET | `/boutiques` | Liste des boutiques |
| GET | `/boutiques/{id}` | Une boutique |
| POST | `/boutiques` | Créer (`code`, `nom`, `enseigneId`, `telephone`, `adresse`) |
| PUT | `/boutiques/{id}` | Modifier |
| DELETE | `/boutiques/{id}` | Supprimer (409 si la boutique a du stock ou des employés) |
| GET | `/boutiques/{id}/films/{filmId}/exemplaires-disponibles` | Exemplaires louables d'un film dans la boutique |
| GET | `/boutiques/{id}/locations-en-retard` | Locations non rendues après la date prévue |
| GET | `/boutiques/chiffre-affaires` | Chiffre d'affaires par boutique |

### Films (catalogue commun)

| Méthode | URL | Description |
|---|---|---|
| GET | `/films` | Tout le catalogue |
| GET | `/films?titre=sabar` | Recherche par titre (méthode dérivée) |
| GET | `/films?categorie=Drame` | Films d'une catégorie (`@NamedQuery Film.findByCategorie`) |
| GET | `/films/{id}` | Un film |
| POST | `/films` | Créer (`titre`, `coutRemplacement`, `langueId`, `classification`, `bonus`, `acteurIds`, `categorieIds`…) |
| PUT | `/films/{id}` | Modifier |
| DELETE | `/films/{id}` | Supprimer (409 si des exemplaires ou tarifs existent) |

### Clients (inscrits au niveau de l'enseigne)

| Méthode | URL | Description |
|---|---|---|
| GET | `/clients` | Liste |
| GET | `/clients/{id}` | Un client |
| POST | `/clients` | Créer (`prenom`, `nom`, `enseigneId`, `email`… ; `numeroCarte` généré si absent) |
| PUT | `/clients/{id}` | Modifier |
| DELETE | `/clients/{id}` | Supprimer (409 s'il a un historique de locations) |
| GET | `/clients/{id}/locations-en-cours` | Locations non rendues du client |

### Locations et exemplaires

| Méthode | URL | Corps | Description |
|---|---|---|---|
| POST | `/locations` | `{"exemplaireId":2,"clientId":6,"employeId":2,"mode":"WAVE"}` | **Louer** : vérifie la disponibilité, l'enseigne du client et le tarif de la boutique ; crée la location et le paiement |
| PUT | `/locations/{id}/retour` | facultatif : `{"employeId":2,"mode":"ESPECES"}` | **Retourner** : clôt la location et facture la pénalité de retard éventuelle |
| GET | `/locations/{id}` | | Une location |
| GET | `/exemplaires/{id}` | | Un exemplaire |
| POST | `/exemplaires/{id}/transfert` | `{"boutiqueDestinationId":2,"motif":"..."}` | Transfert vers une autre boutique de la même enseigne (historisé) |

Valeurs d'enums acceptées : `mode` ∈ `ESPECES`, `CARTE`, `WAVE`, `ORANGE_MONEY` ;
`classification` ∈ `G`, `PG`, `PG_13`, `R`, `NC_17` ;
`bonus` ∈ `BANDE_ANNONCE`, `COMMENTAIRES`, `SCENES_COUPEES`, `COULISSES`.

> Les identifiants des clients et des employés viennent de la même table `personne`
> (héritage `JOINED`). Avec les données de démo, les employés ont les ids 1 à 3 et les
> clients les ids 4 à 6.

Exemple PowerShell :

```powershell
Invoke-RestMethod http://localhost:8080/api/boutiques/chiffre-affaires
Invoke-RestMethod -Method Post http://localhost:8080/api/locations `
  -ContentType "application/json" -Body '{"exemplaireId":2,"clientId":6,"mode":"CARTE"}'
```

---

## II-4 : diagramme du schéma généré (MySQL Workbench)

Après au moins un lancement de l'application, le schéma `dvdshop` existe.

1. Ouvrir **MySQL Workbench**. Le menu fonctionne sans ouvrir de connexion au préalable.
2. Menu **Database → Reverse Engineer…** (`Ctrl+R`).
3. *Set Parameters for Connecting to a DBMS* : choisir la connexion locale
   (`root@localhost:3306`), puis **Next**. Saisir le mot de passe si demandé.
4. *Connect to DBMS and Fetch Information* : attendre la fin, puis **Next**.
5. *Select the schemas* : cocher **uniquement `dvdshop`**, puis **Next**.
6. *Retrieve and Reverse Engineer Schema Objects* : **Next**.
7. *Select Objects to Reverse Engineer* : laisser **Import MySQL Table Objects** coché
   (18 tables), puis **Execute**, **Next** et **Finish**.
8. Le diagramme EER s'ouvre. Pour le rendre lisible : **Arrange → Autolayout**, puis
   déplacer les tables à la main si besoin. Les relations JOINED (`personne` ← `client`,
   `employe`) et la clé composée de `tarif_film` doivent être visibles.
9. Exporter : **File → Export → Export as PNG…** (ou **Export as Single Page PDF…** /
   **Export as SVG…**). Par exemple, enregistrer `docs/diagramme-dvdshop.png`.
10. Facultatif : **File → Save Model As…** pour garder le modèle `.mwb`.

---

## Choix techniques résumés

* **Un seul schéma** `dvdshop`, clés `BIGINT`, montants `DECIMAL(10,2)` (`BigDecimal`).
* **Héritage `JOINED`** `Personne → Client / Employe` (voir la justification dans `docs/modele.md` §3.2).
* **`@Embeddable Adresse`** au lieu d'une table `address` partagée.
* **`TarifFilm`** avec une clé composée `@EmbeddedId` + `@MapsId` (boutique, film) : un prix par boutique.
* **`@ManyToMany`** `Film ↔ Acteur` et `Film ↔ Categorie`, **`@OneToOne`** `Employe → CompteUtilisateur` (mot de passe BCrypt).
* **Enums en `EnumType.STRING`**, `@ElementCollection` pour les bonus (remplace le `SET` MySQL).
* Logique métier dans les **services `@Transactional`**, requêtes dans les **repositories**
  (remplacent les triggers, vues et procédures). `@Version` sur `Exemplaire` contre les doubles locations.
* L'API renvoie des **DTO** (records Java) : pas de boucle de sérialisation JSON ni
  d'exception de proxy LAZY. `spring.jpa.open-in-view=false`.
* Dépendance `spring-security-crypto` ajoutée **seulement** pour `BCryptPasswordEncoder` :
  Spring Security n'est pas activé et les endpoints ne demandent pas d'authentification.
