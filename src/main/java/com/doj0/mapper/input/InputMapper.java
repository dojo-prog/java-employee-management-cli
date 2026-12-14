package com.doj0.mapper.input;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.UUID;

import com.doj0.domain.enums.EmploymentStatus;
import com.doj0.domain.enums.EmploymentType;
import com.doj0.domain.enums.sorting.SortOrder;

public class InputMapper {

    public UUID toUuid(String value) {
        try {

            if (value == null) return null;
            return UUID.fromString(value);

        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                "Invalid UUID format",
                e
            );
        }
    }

    public LocalDate toLocalDate(String value) {
        try {

            if (value == null) return null;
            return LocalDate.parse(value);
            
        } catch (IllegalArgumentException | DateTimeParseException e) {
            throw new IllegalArgumentException(
                "Invalid date format",
                e
            );
        }
    }

    public LocalDateTime toLocalDateTime(String value) {
        try {

            if (value == null) return null;
            return LocalDateTime.parse(value);
            
        } catch (IllegalArgumentException | DateTimeParseException e) {
            throw new IllegalArgumentException(
                "Invalid datetime format",
                e
            );
        }
    }

    public Boolean toBoolean(String value) {
        try {
            
            return Boolean.parseBoolean(value);
            
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                "Invalid Boolean format",
                e
            );
        }
    }

    public EmploymentType toEmploymentType(String value) {
        try {
            
            if (value == null) return null;
            return EmploymentType.valueOf(value);
            
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                "Invalid employment type",
                e
            );
        }
    }

    public EmploymentStatus toEmploymentStatus(String value) {
        try {
            
            if (value == null) return null;
            return EmploymentStatus.valueOf(value);
            
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                "Invalid employment type",
                e
            );
        }
    }

    public SortOrder toSortOrder(String value) {
        try {
            
            if (value == null) return null;
            return SortOrder.valueOf(value);
            
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                "Invalid sort order",
                e
            );
        }
    }

    public boolean hasValue(
        Object value
    ) {
        return value != null && 
            !value.toString().isBlank();
    }
}
