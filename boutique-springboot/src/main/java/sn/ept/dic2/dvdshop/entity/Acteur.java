package sn.ept.dic2.dvdshop.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.LinkedHashSet;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "acteur")
public class Acteur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "prenom", nullable = false, length = 60)
    private String prenom;

    @Column(name = "nom", nullable = false, length = 60)
    private String nom;

    /** Côté inverse du @ManyToMany Film.acteurs */
    @JsonIgnore
    @ManyToMany(mappedBy = "acteurs")
    private Set<Film> films = new LinkedHashSet<>();

    public Acteur(String prenom, String nom) {
        this.prenom = prenom;
        this.nom = nom;
    }

    public String getNomComplet() {
        return prenom + " " + nom;
    }
}
