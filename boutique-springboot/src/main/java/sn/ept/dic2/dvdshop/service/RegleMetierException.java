package sn.ept.dic2.dvdshop.service;

/** Règle métier violée (exemplaire déjà loué, code déjà utilisé…) -> HTTP 409. */
public class RegleMetierException extends RuntimeException {

    public RegleMetierException(String message) {
        super(message);
    }
}
