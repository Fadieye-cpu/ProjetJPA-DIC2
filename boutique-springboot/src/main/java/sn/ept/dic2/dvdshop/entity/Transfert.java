package sn.ept.dic2.dvdshop.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Historique des transferts d'exemplaires entre boutiques d'une même enseigne
 * (impossible dans l'ancien modèle : inventory.store_id était simplement écrasé).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "transfert")
public class Transfert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "date_transfert", nullable = false)
    private LocalDateTime dateTransfert;

    @Column(name = "motif", length = 255)
    private String motif;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "exemplaire_id", nullable = false)
    private Exemplaire exemplaire;

    // Deux @ManyToOne vers la même entité : noms de colonnes explicites
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "boutique_source_id", nullable = false)
    private Boutique boutiqueSource;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "boutique_destination_id", nullable = false)
    private Boutique boutiqueDestination;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employe_id")
    private Employe employe;
}
