-- ---------------------------------------------------------------------------
-- Correctif de la fonction stock.inventory_in_stock
--
-- Bug dans 01_schema.sql : la fonction est créée dans la base "stock" mais
-- référence la table "rental" sans préfixe. Dans une routine stockée, une
-- table non qualifiée est recherchée dans la base de la routine (stock) ;
-- or rental se trouve dans "boutique" -> erreur à l'exécution :
--   ERROR 1146 (42S02): Table 'stock.rental' doesn't exist
-- (ce qui casse aussi stock.film_in_stock et stock.film_not_in_stock).
--
-- Ce script ne touche qu'à la définition de la fonction, aucune donnée.
-- Exécution : mysql -u root -p < fix_inventory_in_stock.sql
-- ---------------------------------------------------------------------------

USE stock;

DROP FUNCTION IF EXISTS stock.inventory_in_stock;

DELIMITER $$

CREATE FUNCTION stock.inventory_in_stock(p_inventory_id INT) RETURNS BOOLEAN
READS SQL DATA
BEGIN
    DECLARE v_rentals INT;
    DECLARE v_out     INT;

    #AN ITEM IS IN-STOCK IF THERE ARE EITHER NO ROWS IN THE rental TABLE
    #FOR THE ITEM OR ALL ROWS HAVE return_date POPULATED

    SELECT COUNT(*) INTO v_rentals
    FROM boutique.rental
    WHERE inventory_id = p_inventory_id;

    IF v_rentals = 0 THEN
      RETURN TRUE;
    END IF;

    SELECT COUNT(rental_id) INTO v_out
    FROM stock.inventory LEFT JOIN boutique.rental USING(inventory_id)
    WHERE inventory.inventory_id = p_inventory_id
    AND rental.return_date IS NULL;

    IF v_out > 0 THEN
      RETURN FALSE;
    ELSE
      RETURN TRUE;
    END IF;
END $$

DELIMITER ;

-- Vérification (lecture seule) : inventaire 1 en stock ? (1 = oui, 0 = non)
SELECT stock.inventory_in_stock(1) AS inventaire_1_en_stock;
