# II-2 — Nouveau modèle multi-boutiques (from scratch)

Le nouveau modèle est implémenté dans le projet Spring Boot `boutique-springboot`
(package `sn.ept.dic2.dvdshop.entity`). Hibernate génère les tables dans **un nouveau
schéma `dvdshop`**. Les schémas `client`, `boutique` et `stock` de l'ancien modèle ne sont
pas touchés.

Les numéros **(L1)**, **(L2)**… renvoient au tableau de synthèse de [`limites.md`](limites.md).

---

## 1. Principes généraux

| Choix | Justification |
|---|---|
| **Un seul schéma** `dvdshop` | Supprime le cycle `client ↔ boutique ↔ stock` et les références non qualifiées (L12, L13). Le découpage logique est porté par le code. |
| **Clés `Long` (`BIGINT`) auto-incrémentées** (`GenerationType.IDENTITY`) | Plus aucune limite de capacité (L1, L2, L3). `IDENTITY` correspond à l'`AUTO_INCREMENT` de MySQL. |
| **Montants en `BigDecimal`**, `DECIMAL(10,2)` | Calcul exact (pas d'erreur d'arrondi des `double`), jusqu'à 99 999 999,99 : compatible FCFA (L4). |
| **Enums Java en `@Enumerated(EnumType.STRING)`** | Colonne `VARCHAR` portable et lisible. Ajouter une valeur ne demande pas d'`ALTER TABLE` (L17). Jamais `ORDINAL` : réordonner l'enum corromprait les données. |
| **Logique métier dans les services Java** | Remplace triggers, fonctions et procédures (L15). Elle est testable, versionnée avec le code et visible pour JPA. |
| **Requêtes JPQL dans les repositories** | Remplacent les vues. Spring Data **valide chaque requête au démarrage**, une erreur comme celle d'`inventory_in_stock` est donc détectée immédiatement (L13). |
| **Associations `LAZY`** partout | Pas de chargement en cascade de tout le graphe. L'API renvoie des **DTO** construits dans des méthodes `@Transactional`. |
| **Horodatage** (`@MappedSuperclass Horodatage`) | `dateCreation` / `dateModification` en `DATETIME` (pas de limite 2038), remplis par `@PrePersist` / `@PreUpdate` (L20). |

---

## 2. Diagramme des entités

```mermaid
classDiagram
    direction LR
    class Horodatage { <<MappedSuperclass>> dateCreation; dateModification }
    class Personne { <<abstract>> id; prenom; nom; email; telephone; adresse; actif }
    class Client { numeroCarte; dateInscription }
    class Employe { matricule; role; dateEmbauche }
    class CompteUtilisateur { login; motDePasseHash; derniereConnexion }
    class Adresse { <<Embeddable>> rue; complement; quartier; ville; codePostal; pays }
    class Enseigne { nom; proprietaire; ninea; adresseSiege }
    class Boutique { code; nom; telephone; adresse; active }
    class Film { titre; anneeSortie; dureeMinutes; classification; coutRemplacement; bonus }
    class Exemplaire { codeBarre; etat; dateAcquisition; version }
    class TarifFilm { <<EmbeddedId boutique+film>> prixLocation; dureeLocationJours; penaliteRetardParJour }
    class Location { dateLocation; dateRetourPrevue; dateRetour; prixLocation; penalite }
    class Paiement { montant; datePaiement; mode; type }
    class Transfert { dateTransfert; motif }

    Personne <|-- Client
    Personne <|-- Employe
    Enseigne "1" --> "*" Boutique
    Enseigne "1" --> "*" Client
    Boutique "1" --> "*" Employe
    Employe "1" --> "0..1" CompteUtilisateur
    Film "*" -- "*" Acteur
    Film "*" -- "*" Categorie
    Film "*" --> "1" Langue
    Film "1" --> "*" Exemplaire
    Boutique "1" --> "*" Exemplaire
    Boutique "1" --> "*" TarifFilm
    Film "1" --> "*" TarifFilm
    Exemplaire "1" --> "*" Location
    Client "1" --> "*" Location
    Location "1" --> "*" Paiement
    Boutique "1" --> "*" Paiement
    Exemplaire "1" --> "*" Transfert
```

---

## 3. Entités, relations et cardinalités

### 3.1 Organisation : Enseigne et Boutique

| Entité | Table | Attributs principaux |
|---|---|---|
| `Enseigne` | `enseigne` | `nom` (unique), `proprietaire`, `ninea`, `telephone`, `email`, `adresseSiege` (`@Embedded`) |
| `Boutique` | `boutique` | `code` (unique), `nom`, `telephone`, `adresse` (`@Embedded`), `active` |

* **Enseigne 1 — N Boutique** : `@ManyToOne(fetch = LAZY)` dans `Boutique`,
  `@OneToMany(mappedBy = "enseigne")` dans `Enseigne`.
* *Justification* : la notion d'enseigne/propriétaire qui manquait (L7). Une même base
  peut héberger plusieurs enseignes, chacune avec ses boutiques. Le gérant n'est plus
  une colonne de `boutique` : c'est un `Employe` de rôle `GERANT`. Cela casse la
  dépendance circulaire `store ↔ staff` et permet plusieurs gérants (L6).

### 3.2 Personnes : héritage `JOINED`

```
personne (id, prenom, nom, email UNIQUE, telephone, rue, …, pays, actif, date_creation, date_modification)
   ├── client  (personne_id PK+FK, numero_carte UNIQUE, date_inscription, enseigne_id FK)
   └── employe (personne_id PK+FK, matricule UNIQUE, role, date_embauche, boutique_id FK, compte_id FK UNIQUE)
```

* `Personne` est **abstraite** : `@Entity @Inheritance(strategy = InheritanceType.JOINED)`.
  `Client` et `Employe` l'étendent, avec `@PrimaryKeyJoinColumn(name = "personne_id")`.
* **Pourquoi `JOINED`** plutôt que les autres stratégies :

| Stratégie | Avantages | Inconvénients pour notre cas |
|---|---|---|
| `SINGLE_TABLE` | Une seule table, pas de jointure, la plus rapide | Les colonnes propres aux sous-classes (`numero_carte`, `matricule`, `role`, `boutique_id`…) doivent être **nullables** : impossible d'imposer `NOT NULL` sur `employe.boutique_id`. La table mélange deux populations. |
| `TABLE_PER_CLASS` | Une table complète par classe concrète | Les requêtes polymorphes (« toutes les personnes ») font des `UNION`. L'`IDENTITY` de MySQL n'est **pas** utilisable (les ids doivent être uniques entre les tables). |
| **`JOINED`** ✅ | Modèle **normalisé**, contraintes `NOT NULL` et FK **propres à chaque sous-classe**, pas de colonne inutile, `email` unique pour toutes les personnes | Une jointure `personne ⋈ client` pour charger un client. C'est un coût négligeable avec des clés indexées. |

* **Client N — 1 Enseigne** : le client est inscrit **au niveau de l'enseigne** et peut
  louer dans **toutes** ses boutiques (L5). Une seule fiche et un seul historique.
* **Employe N — 1 Boutique** : affectation courante. **`role`** est un enum
  (`GERANT`, `VENDEUR`, `MAGASINIER`, `ADMIN`) en `EnumType.STRING` (L6, L19).
* Les **adresses** sont des valeurs `@Embeddable` copiées dans chaque ligne : modifier
  l'adresse d'un client ne peut plus modifier celle d'une boutique (L11).

### 3.3 Sécurité : `CompteUtilisateur` en `@OneToOne`

* **Employe 1 — 0..1 CompteUtilisateur** :
  `@OneToOne(fetch = LAZY, cascade = ALL, orphanRemoval = true) @JoinColumn(name = "compte_id", unique = true)`.
* `login` **unique**, `motDePasseHash` en **BCrypt** (60 caractères, sel aléatoire
  intégré, coût réglable) au lieu du SHA-1 non salé (L19).
* *Justification* : les identifiants de connexion sont séparés des données RH. Lire la
  liste des employés n'expose aucun hash, et un employé peut exister sans compte
  (magasinier sans accès à l'application).

### 3.4 Catalogue commun : Film, Acteur, Categorie, Langue

| Entité | Table | Attributs |
|---|---|---|
| `Film` | `film` | `titre`, `description`, `anneeSortie` (`Integer`), `dureeMinutes`, `classification` (enum), `coutRemplacement` (`BigDecimal`), `bonus` |
| `Acteur` | `acteur` | `prenom`, `nom` |
| `Categorie` | `categorie` | `nom` (unique) |
| `Langue` | `langue` | `code` ISO (unique), `nom` |

* **Film N — N Acteur** : `@ManyToMany @JoinTable(name = "film_acteur")` côté `Film`
  (propriétaire), `@ManyToMany(mappedBy = "acteurs")` côté `Acteur`.
* **Film N — N Categorie** : idem, table `film_categorie`.
* *Justification du `@ManyToMany` pur* : dans l'ancien modèle, `film_actor` et
  `film_category` ne portaient qu'un `last_update` technique. Sans attribut métier sur
  l'association, un `@ManyToMany` est plus simple qu'une entité d'association.
* **Film N — 1 Langue** (`langue`, obligatoire) et **N — 0..1 Langue**
  (`langueOriginale`) : deux `@ManyToOne` vers la même entité.
* `classification` : enum `Classification` (`G`, `PG`, `PG_13`, `R`, `NC_17`) en
  `EnumType.STRING`. Il remplace l'`ENUM` MySQL sans `AttributeConverter` (L17).
* `bonus` : `@ElementCollection` d'un enum `Bonus`, dans la table `film_bonus
  (film_id, bonus)`. Il remplace la colonne `SET` (1re forme normale respectée), et on
  peut chercher « les films avec bande-annonce » (L17).
* **Le film ne porte plus de prix** : le catalogue est commun, le prix dépend de la
  boutique (voir 3.6).
* `film_text` et ses triggers disparaissent (L14).

### 3.5 Stock physique : Exemplaire et Transfert

* **Exemplaire** (table `exemplaire`) : un DVD physique, avec `codeBarre` unique,
  `etat` (enum `BON`, `ABIME`, `PERDU`, `RETIRE`), `dateAcquisition`,
  `nombreLocations`, et **`@Version`** (verrou optimiste).
  * **Exemplaire N — 1 Film** et **N — 1 Boutique** : `@ManyToOne(LAZY)`, avec les
    `@OneToMany(mappedBy)` inverses dans `Film` et `Boutique`.
  * *Justification* : le **film** (œuvre, catalogue commun) est séparé de l'**exemplaire**
    (objet physique dans une boutique). C'est l'équivalent de `inventory`, mais avec un état.
  * `@Version` : si deux vendeurs louent le même DVD en même temps, la seconde
    transaction échoue (`OptimisticLockException`) au lieu de créer deux locations
    ouvertes (L16).
* **Transfert** (table `transfert`) : `exemplaire`, `boutiqueSource`,
  `boutiqueDestination`, `employe`, `dateTransfert`, `motif`. Quatre `@ManyToOne`,
  dont deux vers `Boutique`. Chaque déplacement de stock est historisé (L9).

### 3.6 Tarif par boutique : `TarifFilm`, clé composée

```java
@Embeddable public class TarifFilmId { Long boutiqueId; Long filmId; }   // + equals/hashCode

@Entity public class TarifFilm {
    @EmbeddedId TarifFilmId id;
    @MapsId("boutiqueId") @ManyToOne(fetch = LAZY) Boutique boutique;
    @MapsId("filmId")     @ManyToOne(fetch = LAZY) Film film;
    BigDecimal prixLocation; Integer dureeLocationJours; BigDecimal penaliteRetardParJour;
}
```

* Table `tarif_film`, **PK (`boutique_id`, `film_id`)**, chacune étant aussi une FK.
* **Boutique 1 — N TarifFilm — N 1 Film** : une association **avec attributs**, d'où une
  entité à part entière plutôt qu'un `@ManyToMany`.
* `@MapsId` : la clé composée est **dérivée** des deux associations. On renseigne
  `boutique` et `film`, Hibernate remplit `id.boutiqueId` et `id.filmId`. Les colonnes
  ne sont pas dupliquées.
* *Justification* : prix, durée et pénalité **par boutique** (L8). La clé composée
  garantit qu'un film n'a **qu'un seul** tarif par boutique.

### 3.7 Activité : Location et Paiement

* **Location** (table `location`) : `dateLocation`, `dateRetourPrevue`, `dateRetour`
  (null tant que le DVD n'est pas rendu), et deux **valeurs figées** au moment de la
  location : `prixLocation` et `penaliteRetardParJour`. S'y ajoute `penalite`,
  calculée au retour.
  * `@ManyToOne(LAZY)` vers `Exemplaire`, `Client`, `Boutique` (boutique de location),
    `Employe` (nullable). Les `@OneToMany(mappedBy)` inverses sont dans `Exemplaire`
    et `Client`.
  * *Justification* : figer le prix conserve l'historique, même si le tarif de la
    boutique change ensuite (L8). La règle « un exemplaire n'a qu'une location ouverte »
    est vérifiée en Java (`LocationService`) et protégée par `@Version` (L16).
* **Paiement** (table `paiement`) : `montant` (`BigDecimal`), `datePaiement`,
  `mode` (enum `ESPECES`, `CARTE`, `WAVE`, `ORANGE_MONEY`), `type` (enum `LOCATION`,
  `PENALITE_RETARD`).
  * **Paiement N — 1 Location** (`@OneToMany(mappedBy = "location")` inverse),
    **N — 1 Client**, **N — 1 Boutique**, **N — 0..1 Employe**.
  * *Justification* : le paiement porte **directement sa boutique**, le chiffre
    d'affaires est donc une simple agrégation (L10). Le `type` distingue location et
    pénalité.

---

## 4. Remplacement des vues et procédures par des requêtes JPA

| Ancien objet MySQL | Remplacement |
|---|---|
| `stock.inventory_in_stock`, `film_in_stock`, `film_not_in_stock` | `ExemplaireRepository.findDisponibles(filmId, boutiqueId, etats)` : `@Query` JPQL avec `NOT EXISTS` sur les locations ouvertes |
| `stock.inventory_held_by_customer` | `LocationRepository.findByExemplaireIdAndDateRetourIsNull(...)` : méthode dérivée |
| `boutique.sales_by_store` | `PaiementRepository.chiffreAffairesParBoutique()` : `@Query` JPQL `SUM … GROUP BY` avec projection DTO (`select new …`) |
| `stock.film_list` (par catégorie) | `@NamedQuery("Film.findByCategorie")`, appelée par `FilmRepository.findByCategorie(nom)` |
| `client.customer_list`, `staff_list` | DTO `ClientResponse` construits dans `ClientService` |
| Triggers `ins_film` / `upd_film` / `del_film` | Supprimés (plus de `film_text`) |

---

## 5. Récapitulatif des notions JPA illustrées

| Notion | Où |
|---|---|
| `@ManyToOne` / `@OneToMany(mappedBy)` bidirectionnels, `LAZY` | `Enseigne ↔ Boutique`, `Enseigne ↔ Client`, `Boutique ↔ Employe`, `Boutique ↔ Exemplaire`, `Film ↔ Exemplaire`, `Exemplaire ↔ Location`, `Client ↔ Location`, `Location ↔ Paiement` |
| `@OneToOne` | `Employe → CompteUtilisateur` |
| `@ManyToMany` + `@JoinTable` / `mappedBy` | `Film ↔ Acteur`, `Film ↔ Categorie` |
| `@EmbeddedId` + `@MapsId` | `TarifFilm` / `TarifFilmId` |
| Héritage `JOINED` | `Personne` → `Client`, `Employe` |
| `@MappedSuperclass` | `Horodatage` |
| `@Embeddable` / `@Embedded` | `Adresse` (dans `Personne`, `Boutique`, `Enseigne`) |
| `@Enumerated(EnumType.STRING)` | `Classification`, `RoleEmploye`, `EtatExemplaire`, `ModePaiement`, `TypePaiement`, `Bonus` |
| `@ElementCollection` | `Film.bonus` |
| `@Version` | `Exemplaire` |
| `@NamedQuery` | `Film.findByCategorie` |
| `@Query` JPQL | `ExemplaireRepository.findDisponibles`, `PaiementRepository.chiffreAffairesParBoutique`, `LocationRepository.findEnRetard` |
| Méthodes dérivées | `existsByCode`, `findByTitreContainingIgnoreCaseOrderByTitreAsc`, `existsByExemplaireIdAndDateRetourIsNull`, … |
| Callbacks `@PrePersist` / `@PreUpdate` | `Horodatage` |
