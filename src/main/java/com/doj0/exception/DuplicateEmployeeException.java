package com.doj0.exception;

public class DuplicateEmployeeException extends RuntimeException {

    public DuplicateEmployeeException() {
        super("This employee already exists");
    }

    public DuplicateEmployeeException(String message) {
        super(message);
    }
}
