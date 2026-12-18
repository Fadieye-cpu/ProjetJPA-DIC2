package sn.ept.dic2;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;
import sn.ept.dic2.stock.Film;
import sn.ept.dic2.stock.Language;
import sn.ept.dic2.stock.Rating;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

/**
 * Question I-2 : ajout d'un film avec em.persist dans une transaction,
 * puis vérification par SQL natif que le trigger ins_film l'a recopié dans
 * stock.film_text et qu'il apparaît dans la vue stock.film_list.
 *
 * Usage : AjoutFilm ["TITRE DU FILM"]
 */
public class AjoutFilm {

    public static void main(String[] args) {
        String titre = args.length > 0 ? args[0] : "JPA ACADEMY";

        EntityManagerFactory emf = null;
        EntityManager em = null;
        try {
            emf = Persistence.createEntityManagerFactory("TestJpaPU");
            em = emf.createEntityManager();

            // ----- 1. Insertion dans une transaction -----
            EntityTransaction tx = em.getTransaction();
            Film film = new Film();
            try {
                tx.begin();

                Language langue = em.find(Language.class, (short) 1);   // language_id = 1
                if (langue == null) {
                    throw new IllegalStateException("La langue language_id = 1 n'existe pas");
                }

                film.setTitle(titre);
                film.setDescription("Un film ajouté avec JPA (em.persist)");
                film.setReleaseYear(2026);
                film.setLanguage(langue);
                film.setRentalDuration((short) 5);
                film.setRentalRate(new BigDecimal("2.99"));
                film.setLength(110);
                film.setReplacementCost(new BigDecimal("19.99"));
                film.setRating(Rating.PG_13);
                film.setSpecialFeatures("Trailers,Behind the Scenes");

                em.persist(film);
                tx.commit();
                System.out.println("Film inséré : film_id = " + film.getId() + ", titre = " + film.getTitle());
            } catch (RuntimeException e) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                throw e;
            }

            // ----- 2. Vérification dans stock.film_text (alimentée par le trigger ins_film) -----
            List<?> filmText = em.createNativeQuery(
                            "SELECT film_id, title, description FROM stock.film_text WHERE film_id = ?1")
                    .setParameter(1, film.getId())
                    .getResultList();
            System.out.println();
            System.out.println("stock.film_text : " + (filmText.isEmpty() ? "ABSENT" : "présent"));
            afficher(filmText);

            // ----- 3. Vérification dans la vue stock.film_list -----
            List<?> filmList = em.createNativeQuery(
                            "SELECT FID, title, category, price, length, rating, actors "
                                    + "FROM stock.film_list WHERE FID = ?1")
                    .setParameter(1, film.getId())
                    .getResultList();
            System.out.println();
            System.out.println("stock.film_list : " + (filmList.isEmpty() ? "ABSENT" : "présent"));
            System.out.println("  (FID, title, category, price, length, rating, actors)");
            afficher(filmList);
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
            if (emf != null && emf.isOpen()) {
                emf.close();
            }
        }
    }

    private static void afficher(List<?> lignes) {
        for (Object ligne : lignes) {
            if (ligne instanceof Object[]) {
                System.out.println("  " + Arrays.toString((Object[]) ligne));
            } else {
                System.out.println("  " + ligne);
            }
        }
    }
}
