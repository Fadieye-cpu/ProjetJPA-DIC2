package sn.ept.dic2.dvdshop.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Client inscrit au niveau de l'ENSEIGNE (et non plus d'une boutique) : la même fiche
 * sert dans toutes les boutiques de l'enseigne.
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "client")
@PrimaryKeyJoinColumn(name = "personne_id")
public class Client extends Personne {

    /** Numéro de carte de fidélité, valable dans toutes les boutiques de l'enseigne. */
    @Column(name = "numero_carte", nullable = false, unique = true, length = 30)
    private String numeroCarte;

    @Column(name = "date_inscription", nullable = false)
    private LocalDate dateInscription;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "enseigne_id", nullable = false)
    private Enseigne enseigne;

    @JsonIgnore
    @OneToMany(mappedBy = "client")
    private Set<Location> locations = new LinkedHashSet<>();
}
