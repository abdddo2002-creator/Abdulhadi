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
    PERSON_DOES_NOT_EXIST,
    EMAIL_ALREADY_EXISTS,

    // Validierungsfehler
    VALIDATION_ERROR,
    VERSION_CONFLICT,

    // Technische Fehler
    DATABASE_ERROR,
    INVALID_TIME_RANGE,
    INVALID_TIME_RANGE_Form,
    INTERNAL_SERVER_ERROR,
    FACILITY_DOES_NOT_EXIST,

    // NEU:
    RESERVATION_TIME_INVALID, // Wenn start nach ende liegt
    RESERVATION_CONFLICT, // Wenn der Raum schon belegt ist

    LOGIN_FAILED, ACCESS_DENIED, NOT_FOUND, RESERVATION_DURATION_TOO_LONG,
    LOCATION_ALREADY_EXISTS, ASSET_ALREADY_EXISTS, ASSET_TYPE_ALREADY_EXISTS, ENTITY_ALREADY_EXIST, STATUS_CONFLICT

}
