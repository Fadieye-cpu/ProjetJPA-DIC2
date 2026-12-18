package sn.ept.dic2.stock;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Table d'association stock.film_actor (clé composite + colonne last_update)
 */
@Entity
@Table(name = "film_actor", catalog = "stock")
public class FilmActor {

    @EmbeddedId
    private FilmActorId id = new FilmActorId();

    // FK fk_film_actor_actor : alimente id.actorId
    @MapsId("actorId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "actor_id", nullable = false)
    private Actor actor;

    // FK fk_film_actor_film : alimente id.filmId
    @MapsId("filmId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "film_id", nullable = false)
    private Film film;

    @Column(name = "last_update", nullable = false, insertable = false, updatable = false)
    private LocalDateTime lastUpdate;

    public FilmActorId getId() {
        return id;
    }

    public void setId(FilmActorId id) {
        this.id = id;
    }

    public Actor getActor() {
        return actor;
    }

    public void setActor(Actor actor) {
        this.actor = actor;
    }

    public Film getFilm() {
        return film;
    }

    public void setFilm(Film film) {
        this.film = film;
    }

    public LocalDateTime getLastUpdate() {
        return lastUpdate;
    }
}
