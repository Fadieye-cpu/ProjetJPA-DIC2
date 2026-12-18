package sn.ept.dic2.dvdshop.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * Employé affecté à une boutique, avec un rôle explicite.
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "employe")
@PrimaryKeyJoinColumn(name = "personne_id")
public class Employe extends Personne {

    @Column(name = "matricule", nullable = false, unique = true, length = 20)
    private String matricule;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 20)
    private RoleEmploye role;

    @Column(name = "date_embauche", nullable = false)
    private LocalDate dateEmbauche;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "boutique_id", nullable = false)
    private Boutique boutique;

    /**
     * @OneToOne unidirectionnel : les identifiants de connexion sont séparés des données
     * RH. cascade ALL + orphanRemoval : le compte vit et meurt avec l'employé.
     */
    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "compte_id", unique = true)
    private CompteUtilisateur compte;
}
