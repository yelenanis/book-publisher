package com.lena.books.publish.exception;

public class JwtKeyGenerationException extends RuntimeException {

    public JwtKeyGenerationException(final String message, final Throwable cause) {
        super(message, cause);
    }
}
