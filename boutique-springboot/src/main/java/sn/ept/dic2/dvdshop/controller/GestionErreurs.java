package sn.ept.dic2.dvdshop.controller;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import sn.ept.dic2.dvdshop.service.RegleMetierException;
import sn.ept.dic2.dvdshop.service.RessourceIntrouvableException;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Traduit les exceptions en réponses HTTP JSON (format RFC 7807 "ProblemDetail"),
 * exploitables par le front Angular.
 */
@RestControllerAdvice
public class GestionErreurs {

    @ExceptionHandler(RessourceIntrouvableException.class)
    public ProblemDetail introuvable(RessourceIntrouvableException e) {
        return probleme(HttpStatus.NOT_FOUND, "Ressource introuvable", e.getMessage());
    }

    @ExceptionHandler(RegleMetierException.class)
    public ProblemDetail regleMetier(RegleMetierException e) {
        return probleme(HttpStatus.CONFLICT, "Règle métier non respectée", e.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail integrite(DataIntegrityViolationException e) {
        return probleme(HttpStatus.CONFLICT, "Contrainte d'intégrité",
                "Opération refusée : la donnée est référencée ailleurs ou viole une contrainte d'unicité");
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ProblemDetail concurrence(OptimisticLockingFailureException e) {
        return probleme(HttpStatus.CONFLICT, "Modification concurrente",
                "La donnée a été modifiée par un autre utilisateur, veuillez réessayer");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail validation(MethodArgumentNotValidException e) {
        ProblemDetail pd = probleme(HttpStatus.BAD_REQUEST, "Données invalides", "Certains champs sont invalides");
        Map<String, String> erreurs = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors()
                .forEach(fe -> erreurs.putIfAbsent(fe.getField(), fe.getDefaultMessage()));
        pd.setProperty("erreurs", erreurs);
        return pd;
    }

    private ProblemDetail probleme(HttpStatus statut, String titre, String detail) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(statut, detail);
        pd.setTitle(titre);
        return pd;
    }
}
