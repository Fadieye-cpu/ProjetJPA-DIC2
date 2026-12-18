package sn.ept.dic2.stock;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

/**
 * Clé primaire composite de stock.film_actor : (actor_id, film_id)
 */
@Embeddable
public class FilmActorId implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "actor_id", nullable = false, columnDefinition = "smallint UNSIGNED")
    private Integer actorId;

    @Column(name = "film_id", nullable = false, columnDefinition = "smallint UNSIGNED")
    private Integer filmId;

    public FilmActorId() {
    }

    public FilmActorId(Integer actorId, Integer filmId) {
        this.actorId = actorId;
        this.filmId = filmId;
    }

    public Integer getActorId() {
        return actorId;
    }

    public void setActorId(Integer actorId) {
        this.actorId = actorId;
    }

    public Integer getFilmId() {
        return filmId;
    }

    public void setFilmId(Integer filmId) {
        this.filmId = filmId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof FilmActorId)) return false;
        FilmActorId that = (FilmActorId) o;
        return Objects.equals(actorId, that.actorId) && Objects.equals(filmId, that.filmId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(actorId, filmId);
    }
}
