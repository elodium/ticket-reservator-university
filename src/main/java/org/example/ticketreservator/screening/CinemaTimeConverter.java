package org.example.ticketreservator.screening;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class CinemaTimeConverter implements AttributeConverter<LocalDateTime, String> {

    // ISO local times sort chronologically in SQLite and do not depend on the JVM time zone.
    @Override
    public String convertToDatabaseColumn(LocalDateTime value) {
        return value == null ? null : value.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
    }

    @Override
    public LocalDateTime convertToEntityAttribute(String value) {
        return value == null ? null : LocalDateTime.parse(value);
    }
}
