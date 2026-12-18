package sn.ept.dic2.dvdshop.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "langue")
public class Langue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Code ISO 639-1 (fr, en, wo…) */
    @Column(name = "code", nullable = false, unique = true, length = 5)
    private String code;

    @Column(name = "nom", nullable = false, length = 50)
    private String nom;

    public Langue(String code, String nom) {
        this.code = code;
        this.nom = nom;
    }
}
