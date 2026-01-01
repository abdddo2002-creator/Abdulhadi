package de.unibremen.cs.swp.bokerfi.service.error;

/**
 * Enthält alle fachlichen Fehlercodes der Anwendung.
 * Diese Codes werden im API-Response an den Client zurückgegeben.
 */
public enum BokerfiErrorCode {

    // Allgemeine Fehler
    UNKNOWN_ERROR,
    INVALID_REQUEST,

    // Personenbezogene Fehler
    PERSON_NOT_FOUND,
    PERSON_ALREADY_EXISTS,
    PERSON_INVALID_DATA,
    ENTITY_DOES_NOT_EXIST,

    // Validierungsfehler
    VALIDATION_ERROR,

    // Technische Fehler
    DATABASE_ERROR,
    INTERNAL_SERVER_ERROR
}
