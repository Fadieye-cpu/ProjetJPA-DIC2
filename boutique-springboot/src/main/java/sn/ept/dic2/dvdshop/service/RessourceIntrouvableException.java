package sn.ept.dic2.dvdshop.service;

/** Ressource inexistante -> HTTP 404 (voir controller.GestionErreurs). */
public class RessourceIntrouvableException extends RuntimeException {

    public RessourceIntrouvableException(String ressource, Object id) {
        super(ressource + " introuvable : " + id);
    }
}
