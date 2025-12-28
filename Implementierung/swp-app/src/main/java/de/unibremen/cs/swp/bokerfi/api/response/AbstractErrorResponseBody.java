package de.unibremen.cs.swp.bokerfi.api.response;

import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class AbstractErrorResponseBody {
    /**
     * Zeitpunkt des Auftretens des Fehlers.
     */
    private final LocalDateTime timestamp = LocalDateTime.now();

}
