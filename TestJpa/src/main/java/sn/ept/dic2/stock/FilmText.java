package sn.ept.dic2.stock;

import jakarta.persistence.*;

/**
 * Table stock.film_text (avec index FULLTEXT sur title, description).
 *
 * Aucune clé étrangère dans le schéma : la table est alimentée par les
 * triggers de stock.film. film_id n'est donc pas auto-incrémenté
 * (pas de @GeneratedValue) et aucune relation JPA n'est déduite.
 * À ne pas modifier par JPA : laisser les triggers la maintenir.
 */
@Entity
@Table(name = "film_text", catalog = "stock")
public class FilmText {

    @Id
    @Column(name = "film_id", nullable = false, columnDefinition = "smallint UNSIGNED")
    private Integer id;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "description", columnDefinition = "text")
    private String description;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
