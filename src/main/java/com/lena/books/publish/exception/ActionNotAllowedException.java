package com.lena.books.publish.exception;

public class ActionNotAllowedException extends RuntimeException{
    public ActionNotAllowedException (final String message) {
        super(message);
    }
}
