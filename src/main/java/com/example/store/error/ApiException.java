package com.example.store.error;

public abstract class ApiException extends RuntimeException {
    protected ApiException(String message) { super(message); }
}
