package com.doj0.exception;

public class DuplicateDepartmentException extends RuntimeException {

    DuplicateDepartmentException() {
        super("This department already exists");
    }

    DuplicateDepartmentException(String message) {
        super(message);
    }
}
