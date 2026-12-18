package sn.ept.dic2.dvdshop.entity;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * Colonnes d'audit communes (remplace les "last_update TIMESTAMP ON UPDATE" de l'ancien
 * modèle). @MappedSuperclass : pas de table propre, les colonnes sont recopiées dans la
 * table de chaque entité qui en hérite.
 */
@Getter
@MappedSuperclass
public abstract class Horodatage {

    @Column(name = "date_creation", nullable = false, updatable = false)
    private LocalDateTime dateCreation;

    @Column(name = "date_modification", nullable = false)
    private LocalDateTime dateModification;

    @PrePersist
    protected void avantInsertion() {
        LocalDateTime maintenant = LocalDateTime.now();
        dateCreation = maintenant;
        dateModification = maintenant;
    }

    @PreUpdate
    protected void avantMiseAJour() {
        dateModification = LocalDateTime.now();
    }
}
