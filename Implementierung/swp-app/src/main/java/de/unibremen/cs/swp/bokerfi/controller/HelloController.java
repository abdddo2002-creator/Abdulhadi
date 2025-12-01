package de.unibremen.cs.swp.bokerfi.controller;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * REST-Controller, der einen einfachen "Hello World"-Endpunkt bereitstellt.
 * <p>
 * Diese Klasse stellt einen HTTP-GET-Endpunkt unter {@code /api/hello} zur Verfügung,
 * der als JSON eine Begrüßungsnachricht zurückliefert.
 * </p>
 * @author K. Hölscher
 * @version 2025-10-01
 */
@RestController
public class HelloController {

    private static final Logger log = LoggerFactory.getLogger(HelloController.class);
    /**
     * Erzeugt eine neue Instanz des {@code HelloController}.
     */
    public HelloController() {
        // Standardkonstruktor, explizit für Javadoc-Generierung
    }

    /**
     * Behandelt GET-Anfragen für {@code /api/hello}.
     * <p>
     * Gibt ein JSON-Objekt mit der Nachricht {@code "Hello SWP!"} zurück.
     * </p>
     *
     * @return Eine Map mit dem Schlüssel {@code message} und dem Wert {@code Hello SWP!}.
     */
    @GetMapping("/api/hello")
    public Map<String, String> hello() {
        log.trace("Method hello has been called.");
        return Map.of("message", "Hello SWP!");
    }

}
