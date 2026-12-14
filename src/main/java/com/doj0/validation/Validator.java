package com.doj0.validation;

import java.util.regex.Pattern;

public class Validator {

    private static final Pattern EMAIL_PATTERN =
        Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
        );

    private static final Pattern PH_PHONE_PATTERN =
        Pattern.compile(
            "^(09\\d{9}|\\+639\\d{9})$"
        );

    protected void validateEmail(String email) {

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                "Email cannot be empty."
            );
        }

        if (!EMAIL_PATTERN.matcher(email.trim()).matches()) {
            throw new IllegalArgumentException(
                "Invalid email format."
            );
        }
    }

    protected void validatePhoneNumber(String phoneNumber) {

        if (phoneNumber == null || phoneNumber.isBlank()) {
            throw new IllegalArgumentException(
                "Phone number cannot be empty."
            );
        }

        if (!PH_PHONE_PATTERN.matcher(
            phoneNumber.trim()
        ).matches()) {
            throw new IllegalArgumentException(
                "Invalid Philippine phone number."
            );
        }
    }

    // General Validation

    protected void validateReqField(
        Object value, 
        String fieldName
    ) {
        if (value == null || 
            value.toString().isBlank()
        ) {
            throw new IllegalArgumentException(
                fieldName + " is required"
            );
        }
    }

    protected void validateReqString(
        String value, 
        String fieldName
    ) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                fieldName + " cannot be blank"
            );
        }
    }

    protected void validateSize(
        String value, 
        String fieldName, 
        int min 
    ) {
        validateReqString(value, fieldName);

        if (value.length() < min) {
            throw new IllegalArgumentException(
                fieldName + " must be at least " 
                + min + " characters long"
            );
        }
    }

    protected void validateSize(
        String value, 
        String fieldName, 
        int min,
        int max 
    ) {
        validateReqString(value, fieldName);

        if (value.length() < min) {
            throw new IllegalArgumentException(
                fieldName + " must be at least " 
                + min + " characters long"
            );
        }

        if (value.length() > max) {
            throw new IllegalArgumentException(
                fieldName + " cannot exceed " 
                + max + " characters"
            );
        }
    }

}
