package com.avance1DWI.clinica_backend.service;

public class GitHubImageStorageException extends RuntimeException {

    public GitHubImageStorageException(String message) {
        super(message);
    }

    public GitHubImageStorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
