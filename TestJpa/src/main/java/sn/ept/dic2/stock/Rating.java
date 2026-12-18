package sn.ept.dic2.stock;

/**
 * Valeurs de la colonne stock.film.rating : ENUM('G','PG','PG-13','R','NC-17').
 *
 * "PG-13" et "NC-17" ne sont pas des identifiants Java valides : on ne peut donc
 * pas utiliser @Enumerated(EnumType.STRING). La conversion se fait avec
 * {@link RatingConverter}, à partir de la valeur SQL stockée dans chaque constante.
 */
public enum Rating {
    G("G"),
    PG("PG"),
    PG_13("PG-13"),
    R("R"),
    NC_17("NC-17");

    private final String sqlValue;

    Rating(String sqlValue) {
        this.sqlValue = sqlValue;
    }

    public String getSqlValue() {
        return sqlValue;
    }

    public static Rating fromSqlValue(String value) {
        for (Rating r : values()) {
            if (r.sqlValue.equals(value)) {
                return r;
            }
        }
        throw new IllegalArgumentException("Rating inconnu : " + value);
    }

    @Override
    public String toString() {
        return sqlValue;
    }
}
