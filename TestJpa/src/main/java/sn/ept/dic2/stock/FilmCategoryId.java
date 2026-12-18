package sn.ept.dic2.stock;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

/**
 * Clé primaire composite de stock.film_category : (film_id, category_id)
 */
@Embeddable
public class FilmCategoryId implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "film_id", nullable = false, columnDefinition = "smallint UNSIGNED")
    private Integer filmId;

    @Column(name = "category_id", nullable = false, columnDefinition = "tinyint UNSIGNED")
    private Short categoryId;

    public FilmCategoryId() {
    }

    public FilmCategoryId(Integer filmId, Short categoryId) {
        this.filmId = filmId;
        this.categoryId = categoryId;
    }

    public Integer getFilmId() {
        return filmId;
    }

    public void setFilmId(Integer filmId) {
        this.filmId = filmId;
    }

    public Short getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Short categoryId) {
        this.categoryId = categoryId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof FilmCategoryId)) return false;
        FilmCategoryId that = (FilmCategoryId) o;
        return Objects.equals(filmId, that.filmId) && Objects.equals(categoryId, that.categoryId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(filmId, categoryId);
    }
}
