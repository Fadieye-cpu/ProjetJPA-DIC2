package sn.ept.dic2.stock;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * Convertit Rating (Java) <-> ENUM MySQL ('G','PG','PG-13','R','NC-17').
 */
@Converter
public class RatingConverter implements AttributeConverter<Rating, String> {

    @Override
    public String convertToDatabaseColumn(Rating rating) {
        return rating == null ? null : rating.getSqlValue();
    }

    @Override
    public Rating convertToEntityAttribute(String value) {
        return (value == null || value.isEmpty()) ? null : Rating.fromSqlValue(value);
    }
}
