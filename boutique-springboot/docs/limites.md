# II-1 — Limites du modèle existant

> Contexte : le propriétaire veut gérer **d'autres boutiques** avec le même SGBD, via une
> application Spring Boot + Angular. L'analyse ci-dessous s'appuie sur le script réel
> `sql/01_schema.sql` (structure) et sur `sql/02_data.sql` (volumes actuels).

Volumes présents dans le dump (comptés dans `02_data.sql`) :

| Table | Lignes | Id max | Type de la clé | Capacité max |
|---|---:|---:|---|---:|
| `boutique.store` | 2 | 2 | `TINYINT UNSIGNED` | 255 |
| `boutique.staff` | 2 | 2 | `TINYINT UNSIGNED` | 255 |
| `client.customer` | 599 | 599 | `SMALLINT UNSIGNED` | 65 535 |
| `client.address` | 603 | 605 | `SMALLINT UNSIGNED` | 65 535 |
| `stock.film` | 1 000 | 1 000 | `SMALLINT UNSIGNED` | 65 535 |
| `stock.inventory` | 4 581 | 4 581 | `MEDIUMINT UNSIGNED` | 16 777 215 |
| `boutique.rental` | 16 044 | 16 049 | `INT` (signé) | 2 147 483 647 |
| `boutique.payment` | 16 044 | 16 049 | `SMALLINT UNSIGNED` | 65 535 |

---

## 1. Capacité des types de données

### 1.1 `payment_id SMALLINT UNSIGNED` : la limite la plus urgente

```sql
CREATE TABLE boutique.payment (
  payment_id SMALLINT UNSIGNED NOT NULL AUTO_INCREMENT,
  ...
  rental_id INT DEFAULT NULL,
```

* Les paiements du dump couvrent **environ 9 mois** (du 2005-05-24 au 2006-02-14) pour
  **2 boutiques** et atteignent déjà l'id **16 049**, soit **24,5 %** de la capacité (65 535).
* Au même rythme (~1 780 paiements/mois pour 2 boutiques), la table est saturée après
  **environ 3 ans** d'activité. Avec 10 boutiques, ce délai tombe à **quelques mois**.
* Une fois la limite atteinte, l'auto-incrément ne peut plus avancer et tout `INSERT`
  échoue (MySQL renvoie `ERROR 1062 Duplicate entry '65535' for key ... PRIMARY`) :
  plus aucun paiement ne peut être enregistré, l'activité de caisse s'arrête.
* Incohérence interne : `payment.rental_id` est un `INT` (2,1 milliards) alors que
  `payment_id`, qui grandit au même rythme (environ un paiement par location), est 32 768
  fois plus petit.

### 1.2 `store_id` et `staff_id` en `TINYINT UNSIGNED` (255 max)

```sql
store_id TINYINT UNSIGNED NOT NULL AUTO_INCREMENT,   -- boutique.store
staff_id TINYINT UNSIGNED NOT NULL AUTO_INCREMENT,   -- boutique.staff
```

* **255 boutiques maximum**, et surtout **255 employés pour toute l'entreprise**, toutes
  boutiques confondues. Avec 10 boutiques de 15 personnes et le renouvellement du
  personnel (les anciens employés restent référencés par `rental.staff_id` et
  `payment.staff_id`, on ne peut donc pas les supprimer), la limite est vite atteinte.
* Le type se propage dans toutes les clés étrangères (`customer.store_id`,
  `inventory.store_id`, `rental.staff_id`, `payment.staff_id`, `store.manager_staff_id`) :
  l'agrandir impose de modifier 6 colonnes dans 3 schémas, en supprimant puis recréant
  les contraintes.

### 1.3 `customer_id` et `address_id` en `SMALLINT UNSIGNED` (65 535 max)

* `client.address` contient les adresses des clients **et** des employés **et** des
  boutiques (voir §3.1) : sa capacité est consommée par trois populations.
* 65 535 clients, c'est raisonnable pour une boutique, mais faible pour une enseigne
  multi-boutiques qui accumule les clients inactifs (non supprimables tant qu'ils ont un
  historique de locations).
* De même, `film_id SMALLINT UNSIGNED` limite le catalogue à 65 535 titres.

### 1.4 Montants : `amount DECIMAL(5,2)`, `rental_rate DECIMAL(4,2)`, `replacement_cost DECIMAL(5,2)`

* `DECIMAL(5,2)` : **999,99 maximum**. `DECIMAL(4,2)` : **99,99 maximum**.
* Suffisant en dollars de 2006 (montant max du dump : 11,99), mais **inutilisable en
  francs CFA** : une location à 1 500 FCFA ou une caution de 15 000 FCFA dépasse la capacité.
* Aucune colonne de devise : impossible de faire coexister des boutiques dans des pays
  différents.

---

## 2. Limites fonctionnelles pour le multi-boutiques

### 2.1 Un client appartient à une seule boutique

```sql
CREATE TABLE client.customer (
  store_id TINYINT UNSIGNED NOT NULL,
  ...
  CONSTRAINT fk_customer_store FOREIGN KEY (store_id) REFERENCES boutique.store (store_id)
```

* Le client est rattaché à **une** boutique (`customer.store_id NOT NULL`). Un client de
  la boutique 1 qui loue dans la boutique 2 doit être recréé : il a alors deux
  `customer_id`, son historique est éclaté et les statistiques sont faussées.
* Il n'y a pas de carte de fidélité commune au niveau de l'enseigne.

### 2.2 Un employé travaille dans une seule boutique, avec un seul manager par boutique

```sql
staff.store_id TINYINT UNSIGNED NOT NULL,                 -- une seule boutique
store.manager_staff_id ... UNIQUE KEY idx_unique_manager  -- un seul manager
```

* Pas d'historique d'affectation : muter un employé écrase `staff.store_id`, ses
  anciennes locations semblent alors avoir été faites dans sa nouvelle boutique.
* Le rôle n'existe pas : on sait seulement qu'un employé est « manager » parce qu'il est
  référencé par `store.manager_staff_id`. Impossible d'avoir un adjoint ou un caissier
  avec des droits différents.
* Dépendance circulaire `store.manager_staff_id → staff` et `staff.store_id → store` :
  pour créer une nouvelle boutique, il faut insérer la boutique avec un manager `NULL`,
  puis l'employé, puis mettre à jour la boutique. Le script lui-même doit ajouter la
  contrainte après coup (`ALTER TABLE boutique.store ADD CONSTRAINT fk_store_staff ...`).

### 2.3 Aucune notion d'enseigne ni de propriétaire

* `boutique.store` ne contient que `store_id`, `manager_staff_id` et `address_id` : pas
  de nom, pas de téléphone, pas de lien vers une entité « enseigne » ou « propriétaire ».
* Impossible de distinguer deux réseaux de boutiques gérés dans le même SGBD, ou
  d'attacher des informations légales (NINEA, raison sociale) au propriétaire.

### 2.4 Pas de tarif par boutique

```sql
CREATE TABLE stock.film (
  rental_duration TINYINT UNSIGNED NOT NULL DEFAULT 3,
  rental_rate DECIMAL(4,2) NOT NULL DEFAULT 4.99,
  replacement_cost DECIMAL(5,2) NOT NULL DEFAULT 19.99,
```

* Le prix et la durée de location sont des propriétés **du film** : un même film coûte
  le même prix dans toutes les boutiques. Il est impossible de faire une promotion locale
  ou d'adapter les prix au quartier.
* `payment.amount` n'est relié à aucun tarif : on ne sait pas après coup quel prix était
  en vigueur, ni quelle part est la location ou la pénalité de retard.

### 2.5 Pas de transfert de stock entre boutiques

* `inventory.store_id` est une simple colonne : déplacer un DVD consiste à l'écraser.
  Aucune trace de la date, de l'origine, de la destination ni de l'employé.
* Il n'y a pas d'état de l'exemplaire (abîmé, perdu, en transit). La disponibilité est
  seulement **calculée** par la fonction `stock.inventory_in_stock` (voir §3.3).

### 2.6 Le paiement n'est pas rattaché à une boutique

* `boutique.payment` a `customer_id`, `staff_id` et `rental_id` (nullable), mais pas de
  `store_id`. Pour calculer le chiffre d'affaires par boutique, la vue
  `boutique.sales_by_store` doit faire **7 jointures**
  (`payment → rental → inventory → store → address → city → country`, plus `staff`).
  Les paiements sans location (`rental_id NULL`, autorisé par `ON DELETE SET NULL`) sont
  **ignorés** par cette vue (`INNER JOIN boutique.rental`).

---

## 3. Limites de conception

### 3.1 Table `address` partagée entre trois entités

```sql
CONSTRAINT fk_store_address    FOREIGN KEY (address_id) REFERENCES client.address (address_id)
CONSTRAINT fk_staff_address    FOREIGN KEY (address_id) REFERENCES client.address (address_id)
CONSTRAINT fk_customer_address FOREIGN KEY (address_id) REFERENCES client.address (address_id)
```

* Une même ligne d'adresse peut être partagée par un client, un employé et une boutique.
  Modifier l'adresse d'un client peut alors **modifier par effet de bord** celle d'une
  boutique.
* L'adresse d'une boutique et celle d'un employé sont stockées dans le schéma `client` :
  le découpage en schémas ne correspond donc pas aux responsabilités.
* `address.phone` est `NOT NULL` : une boutique ou un employé sans téléphone fixe
  doit avoir une valeur factice.

### 3.2 Découpage en 3 schémas avec des clés étrangères inter-schémas

| Clé étrangère | De | Vers |
|---|---|---|
| `fk_customer_store` | `client.customer` | `boutique.store` |
| `fk_store_address`, `fk_staff_address` | `boutique.*` | `client.address` |
| `fk_inventory_store` | `stock.inventory` | `boutique.store` |
| `fk_rental_inventory` | `boutique.rental` | `stock.inventory` |
| `fk_rental_customer`, `fk_payment_customer` | `boutique.*` | `client.customer` |

* Les 3 schémas forment un **cycle de dépendances** (`client ↔ boutique ↔ stock`) : on
  ne peut ni sauvegarder, ni restaurer, ni déplacer un schéma seul. Le script doit
  d'ailleurs supprimer `payment`, `rental`, `customer` et `inventory` **avant** les
  `DROP SCHEMA`.
* Le découpage n'apporte ni isolation, ni sécurité (même utilisateur `root`), ni
  passage à l'échelle. Il ne fait qu'ajouter de la complexité.
* Côté JPA, chaque entité doit préciser `@Table(catalog = "...")`. Le schéma par défaut
  de la connexion (`jdbc:mysql://localhost:3306/stock`) ne couvre qu'un tiers des tables.

### 3.3 Références non qualifiées : le bug de `stock.inventory_in_stock`

```sql
CREATE FUNCTION stock.inventory_in_stock(p_inventory_id INT) RETURNS BOOLEAN
...
    SELECT COUNT(*) INTO v_rentals
    FROM rental                                   -- résolu en stock.rental !
    WHERE inventory_id = p_inventory_id;
...
    FROM inventory LEFT JOIN rental USING(inventory_id)
```

* Dans une routine, une table non qualifiée est cherchée dans **la base de la routine**
  (`stock`). `stock.rental` n'existe pas : la fonction lève
  `ERROR 1146 Table 'stock.rental' doesn't exist` à chaque appel.
* Les procédures `stock.film_in_stock` et `stock.film_not_in_stock` qui l'appellent sont
  donc **cassées** elles aussi.
* L'erreur n'est pas détectée au `CREATE FUNCTION` (MySQL ne valide pas les noms de
  tables à la création), seulement à l'exécution. C'est un effet direct du découpage en
  schémas (corrigé dans la Partie I par `sql/fix_inventory_in_stock.sql`).

### 3.4 `film_text` dupliquée par triggers

```sql
CREATE TABLE stock.film_text (film_id ..., title VARCHAR(255), description TEXT, FULLTEXT KEY ...);
CREATE TRIGGER stock.ins_film AFTER INSERT ON stock.film ...
CREATE TRIGGER stock.upd_film AFTER UPDATE ON stock.film ...
CREATE TRIGGER stock.del_film AFTER DELETE ON stock.film ...
```

* `title` et `description` sont **stockés deux fois**. `film_text` n'a pas de clé
  étrangère vers `film` : rien ne garantit la cohérence si les triggers sont désactivés
  ou si un `INSERT` direct est fait dans `film_text`.
* Le trigger `upd_film` compare `old.description != new.description` : si l'une des deux
  valeurs est `NULL`, la comparaison vaut `NULL`, et la mise à jour d'une description
  `NULL` n'est **pas** propagée.
* La table n'est plus utile : InnoDB supporte les index `FULLTEXT` depuis MySQL 5.6, on
  peut donc indexer directement `film(title, description)`.

### 3.5 Logique métier dans des triggers, vues, fonctions et procédures

| Objet MySQL | Rôle métier |
|---|---|
| `stock.inventory_in_stock`, `stock.film_in_stock`, `stock.film_not_in_stock` | disponibilité des exemplaires |
| `stock.inventory_held_by_customer` | qui détient un exemplaire |
| `boutique.sales_by_store`, `boutique.sales_by_film_category` | chiffre d'affaires |
| `stock.film_list`, `stock.nicer_but_slower_film_list`, `stock.actor_info`, `client.customer_list`, `boutique.staff_list` | listes d'affichage |
| `stock.ins_film`, `stock.upd_film`, `stock.del_film` | synchronisation `film_text` |

* **Non portable** : syntaxe propre à MySQL (`DELIMITER`, `GROUP_CONCAT`,
  `CONCAT(... _utf8mb4' ')`, `IF()`).
* **Invisible pour JPA** : Hibernate ne connaît ni les triggers ni les fonctions. Après un
  `em.persist(film)`, la ligne `film_text` existe en base sans qu'aucune entité ne le
  sache. Il faut des requêtes natives pour interroger les vues.
* **Non testable** et non versionnée avec le code Java : la règle « un exemplaire est
  disponible si… » existe en SQL, mais l'application Angular/Spring devra la réécrire de
  toute façon pour réserver un DVD.
* Les vues `film_list` et `nicer_but_slower_film_list` font un `GROUP BY film_id,
  category.name` avec `GROUP_CONCAT` : un film à deux catégories apparaît deux fois.

### 3.6 Types propres à MySQL : `ENUM`, `SET`, `YEAR`, `GEOMETRY`

```sql
rating ENUM('G','PG','PG-13','R','NC-17') DEFAULT 'G',
special_features SET('Trailers','Commentaries','Deleted Scenes','Behind the Scenes'),
release_year YEAR,
location GEOMETRY SRID 0 NOT NULL,          -- client.address
```

* `ENUM` : les valeurs `PG-13` et `NC-17` ne sont pas des identifiants Java, donc
  `@Enumerated(EnumType.STRING)` est impossible et il faut un `AttributeConverter`.
  Ajouter une valeur impose un `ALTER TABLE` sur une table volumineuse.
* `SET` : une seule colonne contient plusieurs valeurs (`'Trailers,Deleted Scenes'`), ce
  qui viole la première forme normale. JPA ne peut la voir que comme une `String`, et on
  ne peut ni indexer ni joindre sur une valeur précise.
* `YEAR` : plage limitée à 1901–2155, et le driver JDBC le renvoie par défaut comme une
  `java.sql.Date`.
* `GEOMETRY NOT NULL` sans valeur par défaut : JPA standard ne connaît pas ce type (il
  faut `hibernate-spatial`). Dans la Partie I, la colonne a été marquée `@Transient` : on
  peut lire les adresses mais **aucune adresse ne peut être insérée** via JPA, et donc
  aucun nouveau client, employé ou boutique.

### 3.7 Autres points de conception

* `last_update TIMESTAMP ... ON UPDATE CURRENT_TIMESTAMP` dans toutes les tables :
  `TIMESTAMP` déborde en **2038**, et la colonne ne dit pas *qui* a modifié.
* `language.name CHAR(20)` : les espaces de fin posent des problèmes de comparaison.
* `rental` a une contrainte `UNIQUE (rental_date, inventory_id, customer_id)` mais rien
  n'empêche de louer un exemplaire **déjà loué** (deux locations ouvertes sur le même
  `inventory_id`). La règle n'existe que dans la fonction (buguée) `inventory_in_stock`.
* `ON DELETE SET NULL` sur `fk_payment_rental` : supprimer une location fait perdre le
  lien comptable du paiement.

---

## 4. Sécurité

```sql
CREATE TABLE boutique.staff (
  username VARCHAR(16) NOT NULL,
  password VARCHAR(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL,
```

* Le mot de passe est un **hash SHA-1 non salé** (40 caractères hexadécimaux ; le dump
  contient `'8cb2237d0679ca88db6464eac60da96345513964'` pour l'employé 1). SHA-1 est
  cassé et rapide à calculer. Sans sel, deux employés avec le même mot de passe ont le
  même hash, et une table arc-en-ciel retrouve les mots de passe courants instantanément.
* `username` n'est **pas unique** (aucune contrainte `UNIQUE`) : deux employés peuvent
  avoir le même identifiant de connexion.
* `password` est nullable : un compte peut exister sans mot de passe.
* **Aucun rôle ni droit** : un employé a soit tous les droits, soit aucun. L'application
  ne peut pas distinguer caissier, gérant et administrateur de l'enseigne.
* Les identifiants de connexion sont mélangés aux données RH (nom, photo `BLOB`, adresse)
  dans la même table : lire la liste du personnel expose les hashs.
* Les clients n'ont aucun compte : impossible de leur ouvrir un espace en ligne (Angular).
* Tout est fait en `root` sur les 3 schémas : pas de compte applicatif aux droits limités.

---

## 5. Synthèse : limite → solution proposée

| # | Limite (modèle existant) | Solution proposée (nouveau modèle `dvdshop`) |
|---|---|---|
| 1 | `payment_id SMALLINT UNSIGNED` : 24,5 % consommés en 9 mois | Toutes les clés en `BIGINT` (`Long` en Java) |
| 2 | `store_id`, `staff_id TINYINT UNSIGNED` (255 max) | `BIGINT` ; aucune limite pratique |
| 3 | `customer_id`, `address_id`, `film_id SMALLINT UNSIGNED` | `BIGINT` |
| 4 | `DECIMAL(5,2)` / `DECIMAL(4,2)`, pas de devise | `BigDecimal` en `DECIMAL(10,2)` (montants en FCFA possibles) |
| 5 | Client rattaché à une seule boutique | Client inscrit au niveau de l'**Enseigne**, utilisable dans toutes ses boutiques |
| 6 | Employé dans une seule boutique, un seul manager, pas de rôle | `Employe` avec `role` (enum `GERANT`, `VENDEUR`, `MAGASINIER`, `ADMIN`) ; plusieurs gérants possibles |
| 7 | Pas d'enseigne / propriétaire | Entité **Enseigne** (propriétaire, NINEA) qui possède N **Boutiques** |
| 8 | Prix et durée de location sur le film | Entité **TarifFilm** (clé composée boutique + film) : prix, durée, pénalité par boutique |
| 9 | Pas de transfert de stock, pas d'état | Entité **Exemplaire** (stock physique) avec `etat` + entité **Transfert** historisée |
| 10 | Paiement sans boutique, CA en 7 jointures | `Paiement` rattaché à sa `Boutique` ; CA par une requête JPQL `@Query` |
| 11 | Table `address` partagée (effets de bord) | `Adresse` en **`@Embeddable`** : copiée dans chaque entité, plus de partage |
| 12 | 3 schémas avec FK inter-schémas, cycle de dépendances | **Un seul schéma** `dvdshop` ; les packages Java portent le découpage logique |
| 13 | Références non qualifiées (`inventory_in_stock`) | Plus de SQL écrit à la main : requêtes JPQL vérifiées au démarrage par Spring Data |
| 14 | `film_text` dupliquée par triggers | Supprimée ; un index sur `film.titre` suffit (ou `FULLTEXT` sur `film` directement) |
| 15 | Logique dans triggers / vues / procédures | Logique dans la couche **service** Java (`@Transactional`), requêtes dans les **repositories** |
| 16 | Double location possible d'un même exemplaire | Contrôle dans `LocationService` + `@Version` (verrou optimiste) sur `Exemplaire` |
| 17 | `ENUM` / `SET` MySQL | Enums Java en `@Enumerated(EnumType.STRING)` (colonne `VARCHAR`) ; `SET` remplacé par une `@ElementCollection` (table de bonus) |
| 18 | `YEAR`, `GEOMETRY NOT NULL` | `Integer anneeSortie` ; pas de colonne spatiale (latitude/longitude en `Double` si besoin) |
| 19 | SHA-1 non salé, `username` non unique, pas de rôles | Entité **CompteUtilisateur** (`@OneToOne` avec `Employe`) : `login` unique, hash **BCrypt** (salé), rôle |
| 20 | Pas d'audit (`last_update` seul, limite 2038) | `dateCreation` / `dateModification` en `LocalDateTime` (`DATETIME`) via `@PrePersist` / `@PreUpdate` |
