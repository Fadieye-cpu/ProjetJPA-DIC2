package sn.ept.dic2.stock;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Table d'association stock.film_category (clé composite + colonne last_update)
 */
@Entity
@Table(name = "film_category", catalog = "stock")
public class FilmCategory {

    @EmbeddedId
    private FilmCategoryId id = new FilmCategoryId();

    // FK fk_film_category_film : alimente id.filmId
    @MapsId("filmId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "film_id", nullable = false)
    private Film film;

    // FK fk_film_category_category : alimente id.categoryId
    @MapsId("categoryId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Column(name = "last_update", nullable = false, insertable = false, updatable = false)
    private LocalDateTime lastUpdate;

    public FilmCategoryId getId() {
        return id;
    }

    public void setId(FilmCategoryId id) {
        this.id = id;
    }

    public Film getFilm() {
        return film;
    }

    public void setFilm(Film film) {
        this.film = film;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public LocalDateTime getLastUpdate() {
        return lastUpdate;
    }
}
