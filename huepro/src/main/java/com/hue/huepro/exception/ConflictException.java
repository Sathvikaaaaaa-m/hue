package com.hue.huepro.exception;

public class ConflictException extends IllegalStateException {
    public ConflictException(String message) {
        super(message);
    }
}