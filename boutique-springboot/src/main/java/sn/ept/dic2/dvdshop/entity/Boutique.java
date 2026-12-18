package sn.ept.dic2.dvdshop.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Boutique d'une enseigne. Le gérant n'est plus une colonne (ancien manager_staff_id) :
 * c'est un Employe de rôle GERANT, ce qui supprime la dépendance circulaire store <-> staff.
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "boutique")
public class Boutique extends Horodatage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code", nullable = false, unique = true, length = 20)
    private String code;

    @Column(name = "nom", nullable = false, length = 100)
    private String nom;

    @Column(name = "telephone", length = 30)
    private String telephone;

    @Embedded
    private Adresse adresse;

    @Column(name = "active", nullable = false)
    private boolean active = true;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "enseigne_id", nullable = false)
    private Enseigne enseigne;

    @JsonIgnore
    @OneToMany(mappedBy = "boutique")
    private Set<Employe> employes = new LinkedHashSet<>();

    @JsonIgnore
    @OneToMany(mappedBy = "boutique")
    private Set<Exemplaire> exemplaires = new LinkedHashSet<>();

    @JsonIgnore
    @OneToMany(mappedBy = "boutique")
    private Set<TarifFilm> tarifs = new LinkedHashSet<>();

    public Boutique(String code, String nom, Adresse adresse, Enseigne enseigne) {
        this.code = code;
        this.nom = nom;
        this.adresse = adresse;
        this.enseigne = enseigne;
    }
}
