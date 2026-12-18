package sn.ept.dic2;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import jakarta.persistence.TypedQuery;
import sn.ept.dic2.stock.Actor;

import java.util.List;

/**
 * Liste tous les acteurs (NamedQuery "Actor.findAll", triée par nom puis prénom).
 */
public class ListActeur {

    public static void main(String[] args) {
        EntityManagerFactory emf = null;
        EntityManager em = null;
        try {
            emf = Persistence.createEntityManagerFactory("TestJpaPU");
            em = emf.createEntityManager();

            TypedQuery<Actor> query = em.createNamedQuery("Actor.findAll", Actor.class);
            List<Actor> acteurs = query.getResultList();

            System.out.printf("%-5s %-20s %-20s%n", "ID", "PRENOM", "NOM");
            for (Actor a : acteurs) {
                System.out.printf("%-5d %-20s %-20s%n", a.getId(), a.getFirstName(), a.getLastName());
            }
            System.out.println(acteurs.size() + " acteur(s)");
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
            if (emf != null && emf.isOpen()) {
                emf.close();
            }
        }
    }
}
