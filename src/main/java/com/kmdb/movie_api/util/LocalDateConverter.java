package com.kmdb.movie_api.util;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Converter(autoApply = true) // Apply this converter globally to all LocalDate fields
public class LocalDateConverter implements AttributeConverter<LocalDate, String> {
    // Define the format for storage (ISO standard)
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;

    // Convert Java object (LocalDate) to Database column type (String/TEXT)
    @Override
    public String convertToDatabaseColumn(LocalDate date) {
        if (date == null) {
            return null;
        }
        return date.format(FORMATTER);
    }

    // Convert Database column type (String/TEXT) back to Java object (LocalDate)
    @Override
    public LocalDate convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.trim().isEmpty()) {
            return null;
        }
        return LocalDate.parse(dbData, FORMATTER);
    }
}
