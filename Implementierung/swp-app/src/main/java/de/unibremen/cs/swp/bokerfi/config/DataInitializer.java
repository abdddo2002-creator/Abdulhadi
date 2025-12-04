package de.unibremen.cs.swp.bokerfi.config;

import de.unibremen.cs.swp.bokerfi.model.Person;
import de.unibremen.cs.swp.bokerfi.service.PersonService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {
    private final PersonService personService;

    public DataInitializer(PersonService pPersonService) {
        personService = pPersonService;
    }

    @Override
    public void run(String... args) {
        // Person 1 erstellen
        Person p1 = new Person("Max", "Mustermann", "max@example.com");
        p1.setPhoneNumber("0123456789");
        p1.setRolle("Student");

        // Person 2 erstellen
        Person p2 = new Person("Erika", "Musterfrau", "erika@example.com");

        // --- Übergabe an den Service ---

        // Hier rufen wir die Service-Methode createPerson() auf, um die Daten dauerhaft zu speichern.
        personService.createPerson(p1);
        personService.createPerson(p2);
    }
}
