package de.unibremen.cs.swp.bokerfi.service.exception;

import de.unibremen.cs.swp.bokerfi.service.error.BokerfiErrorCode;

/**
 * Zentrale Exception für fachliche Fehler in der Anwendung.
 * Wird von der Service-Schicht geworfen und vom GlobalExceptionHandler verarbeitet.
 */
public class BokerfiException extends RuntimeException {

    private final BokerfiErrorCode errorCode;

    public BokerfiException(BokerfiErrorCode errorCode) {
        super(errorCode.name());
        this.errorCode = errorCode;
    }

    public BokerfiErrorCode getBokerfiErrorCode() {
        return errorCode;
    }
}
