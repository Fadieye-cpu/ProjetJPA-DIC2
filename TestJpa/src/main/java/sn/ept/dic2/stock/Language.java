package sn.ept.dic2.stock;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Table stock.language
 */
@Entity
@Table(name = "language", catalog = "stock")
public class Language {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "language_id", nullable = false, columnDefinition = "tinyint UNSIGNED")
    private Short id;

    // CHAR(20) : MySQL supprime les espaces de fin à la lecture
    @Column(name = "name", nullable = false, length = 20, columnDefinition = "char(20)")
    private String name;

    @Column(name = "last_update", nullable = false, insertable = false, updatable = false)
    private LocalDateTime lastUpdate;

    // FK fk_film_language
    @OneToMany(mappedBy = "language")
    private Set<Film> films = new LinkedHashSet<>();

    // FK fk_film_language_original
    @OneToMany(mappedBy = "originalLanguage")
    private Set<Film> filmsOriginalLanguage = new LinkedHashSet<>();

    public Short getId() {
        return id;
    }

    public void setId(Short id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public LocalDateTime getLastUpdate() {
        return lastUpdate;
    }

    public Set<Film> getFilms() {
        return films;
    }

    public void setFilms(Set<Film> films) {
        this.films = films;
    }

    public Set<Film> getFilmsOriginalLanguage() {
        return filmsOriginalLanguage;
    }

    public void setFilmsOriginalLanguage(Set<Film> filmsOriginalLanguage) {
        this.filmsOriginalLanguage = filmsOriginalLanguage;
    }
}
