package com.lawoffice.legalconsultationplatform.exceptions;

/**
 * Base exception class for all application-specific exceptions.
 * Provides common structure for error handling and redirection.
 */
public abstract class BaseApplicationException extends RuntimeException {

    private final String errorCode;
    private final String redirectPath;
    private final Object context;

    protected BaseApplicationException(String message, String errorCode, String redirectPath) {
        super(message);
        this.errorCode = errorCode;
        this.redirectPath = redirectPath;
        this.context = null;
    }

    protected BaseApplicationException(String message, String errorCode, String redirectPath, Object context) {
        super(message);
        this.errorCode = errorCode;
        this.redirectPath = redirectPath;
        this.context = context;
    }

    protected BaseApplicationException(String message, Throwable cause, String errorCode, String redirectPath) {
        super(message, cause);
        this.errorCode = errorCode;
        this.redirectPath = redirectPath;
        this.context = null;
    }

    protected BaseApplicationException(String message, Throwable cause, String errorCode, String redirectPath, Object context) {
        super(message, cause);
        this.errorCode = errorCode;
        this.redirectPath = redirectPath;
        this.context = context;
    }
}