package de.unibremen.cs.swp.bokerfi.controller;

import de.unibremen.cs.swp.bokerfi.model.Person;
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


    
    /**
     * Gibt eine Liste von Beispiel-Personen zurück.
     * Endpunkt: /api/persons
     *
     * @return Liste von Person-Objekten.
     */
    @GetMapping("/api/persons")
    public List<Person> getPersons() {
        log.info("Methode getPersons wurde aufgerufen.");

        // Liste erstellen
        List<Person> personenListe = new ArrayList<>();

        // Person 1 erstellen (Dank @RequiredArgsConstructor einfach Werte übergeben)
        Person p1 = new Person("Max", "Mustermann", "max@example.com");
        // Optionale Werte setzen (dafür haben wir @Setter)
        p1.setPhoneNumber("0123456789");
        p1.setRolle("Student");

        // Person 2 erstellen
        Person p2 = new Person("Erika", "Musterfrau", "erika@example.com");
        
        /*Experiment (wird abstürzen!)
        Person p3 = new Person(null, "Test", "test@test.de");
         */

        // Zur Liste hinzufügen
        personenListe.add(p1);
        personenListe.add(p2);

        return personenListe;
    }
}
