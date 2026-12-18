package sn.ept.dic2.dvdshop.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Location d'un exemplaire par un client. Le prix et la pénalité journalière sont
 * FIGÉS au moment de la location (l'historique reste juste si le tarif change).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "location", indexes = {
        @Index(name = "idx_location_retour", columnList = "date_retour"),
        @Index(name = "idx_location_prevue", columnList = "date_retour_prevue")
})
public class Location extends Horodatage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "date_location", nullable = false)
    private LocalDateTime dateLocation;

    @Column(name = "date_retour_prevue", nullable = false)
    private LocalDateTime dateRetourPrevue;

    /** NULL tant que l'exemplaire n'est pas rendu */
    @Column(name = "date_retour")
    private LocalDateTime dateRetour;

    @Column(name = "prix_location", nullable = false, precision = 10, scale = 2)
    private BigDecimal prixLocation;

    @Column(name = "penalite_retard_par_jour", nullable = false, precision = 10, scale = 2)
    private BigDecimal penaliteRetardParJour;

    /** Calculée au retour (0 si rendu à temps) */
    @Column(name = "penalite", precision = 10, scale = 2)
    private BigDecimal penalite;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "exemplaire_id", nullable = false)
    private Exemplaire exemplaire;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    /** Boutique où la location a été faite (l'exemplaire peut être transféré ensuite) */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "boutique_id", nullable = false)
    private Boutique boutique;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employe_id")
    private Employe employe;

    @JsonIgnore
    @OneToMany(mappedBy = "location")
    private Set<Paiement> paiements = new LinkedHashSet<>();

    public boolean estEnCours() {
        return dateRetour == null;
    }
}
