package de.unibremen.cs.swp.bokerfi.controller;

import de.unibremen.cs.swp.bokerfi.model.Person;
import de.unibremen.cs.swp.bokerfi.service.PersonService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

/**
 * Controller zur Verwaltung von Personen-Ressourcen.
 */
@RestController
@Slf4j // Für das Logging
public class PersonController {

    // Ein privates Attribut vom Typ PersonService
    private final PersonService personService;
    //Konstruktor für das Attribut
    public PersonController(PersonService personService) {
        this.personService = personService;
    }

    /**
     * Gibt eine Liste von Beispiel-Personen zurück.
     * Endpunkt: /api/persons
     *
     * @return Liste von Person-Objekten.
     */
    @GetMapping("/api/persons")
    public List<Person> getPersons() {
        log.info("Methode getPersons wurde aufgerufen.");

        //Holt lediglich die Liste aller Personen vom Service-Objekt und diese gibt sie dann direkt zurück
        return personService.findAll();

    }
}
