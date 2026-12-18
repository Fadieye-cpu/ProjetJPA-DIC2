package sn.ept.dic2.stock;

import jakarta.persistence.*;
import sn.ept.dic2.boutique.Rental;
import sn.ept.dic2.boutique.Store;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Table stock.inventory
 */
@Entity
@Table(name = "inventory", catalog = "stock")
public class Inventory {

    // MEDIUMINT UNSIGNED (0..16 777 215) -> Integer
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "inventory_id", nullable = false, columnDefinition = "mediumint UNSIGNED")
    private Integer id;

    // FK fk_inventory_film -> stock.film
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "film_id", nullable = false)
    private Film film;

    // FK fk_inventory_store -> boutique.store (relation inter-schémas)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "store_id", nullable = false)
    private Store store;

    @Column(name = "last_update", nullable = false, insertable = false, updatable = false)
    private LocalDateTime lastUpdate;

    @OneToMany(mappedBy = "inventory")
    private Set<Rental> rentals = new LinkedHashSet<>();

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Film getFilm() {
        return film;
    }

    public void setFilm(Film film) {
        this.film = film;
    }

    public Store getStore() {
        return store;
    }

    public void setStore(Store store) {
        this.store = store;
    }

    public LocalDateTime getLastUpdate() {
        return lastUpdate;
    }

    public Set<Rental> getRentals() {
        return rentals;
    }

    public void setRentals(Set<Rental> rentals) {
        this.rentals = rentals;
    }
}
