package de.unibremen.cs.swp.bokerfi.api.controller;

import lombok.extern.slf4j.Slf4j; // Wichtig: Der neue Import für Lombok
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * REST-Controller, der einen einfachen "Hello World"-Endpunkt bereitstellt.
 * <p>
 * Diese Klasse stellt einen HTTP-GET-Endpunkt unter {@code /api/hello} zur
 * Verfügung,
 * der als JSON eine Begrüßungsnachricht zurückliefert.
 * </p>
 * 
 * @author K. Hölscher
 * @author Abdulhadi
 * @author Alex
 * @version 2025-10-01
 */
@RestController
@Slf4j // <--- Hier ist die Änderung: Erzeugt automatisch das 'log'-Objekt
public class HelloController {

    // Die manuelle Erstellung (private static final Logger log...) wurde GELÖSCHT.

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
     * @return Eine Map mit dem Schlüssel {@code message} und dem Wert
     *         {@code Hello SWP!}.
     */
    @GetMapping("/hello")
    public Map<String, String> hello() {
        // 'log' ist jetzt dank @Slf4j verfügbar, ohne dass du es definieren musstest
        log.trace("Method hello has been called.");
        return Map.of("message", "Hello SWP!");
    }

}