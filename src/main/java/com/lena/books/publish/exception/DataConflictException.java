package com.lena.books.publish.exception;

public class DataConflictException extends RuntimeException {
    public DataConflictException (final String message) {
        super(message);
    }
}
