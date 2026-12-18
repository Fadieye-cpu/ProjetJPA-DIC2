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
 * Exemplaire physique (DVD) d'un film, détenu par une boutique (ancien stock.inventory).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "exemplaire")
public class Exemplaire extends Horodatage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code_barre", nullable = false, unique = true, length = 30)
    private String codeBarre;

    @Enumerated(EnumType.STRING)
    @Column(name = "etat", nullable = false, length = 15)
    private EtatExemplaire etat = EtatExemplaire.BON;

    @Column(name = "date_acquisition")
    private LocalDate dateAcquisition;

    @Column(name = "nombre_locations", nullable = false)
    private int nombreLocations = 0;

    /**
     * Verrou optimiste : chaque location modifie l'exemplaire (nombreLocations++), donc
     * incrémente la version. Si deux transactions louent le même DVD en même temps, la
     * seconde échoue (OptimisticLockException) au lieu de créer deux locations ouvertes.
     */
    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "film_id", nullable = false)
    private Film film;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "boutique_id", nullable = false)
    private Boutique boutique;

    @JsonIgnore
    @OneToMany(mappedBy = "exemplaire")
    private Set<Location> locations = new LinkedHashSet<>();

    public Exemplaire(String codeBarre, Film film, Boutique boutique) {
        this.codeBarre = codeBarre;
        this.film = film;
        this.boutique = boutique;
        this.dateAcquisition = LocalDate.now();
    }
}
