package com.doj0.exception;

public class DuplicateDepartmentException extends RuntimeException {

    public DuplicateDepartmentException() {
        super("This department already exists");
    }

    public DuplicateDepartmentException(String message) {
        super(message);
    }
}
