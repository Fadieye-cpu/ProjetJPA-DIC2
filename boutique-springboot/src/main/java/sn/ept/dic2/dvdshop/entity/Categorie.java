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
@Table(name = "categorie")
public class Categorie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nom", nullable = false, unique = true, length = 50)
    private String nom;

    /** Côté inverse du @ManyToMany Film.categories */
    @JsonIgnore
    @ManyToMany(mappedBy = "categories")
    private Set<Film> films = new LinkedHashSet<>();

    public Categorie(String nom) {
        this.nom = nom;
    }
}
