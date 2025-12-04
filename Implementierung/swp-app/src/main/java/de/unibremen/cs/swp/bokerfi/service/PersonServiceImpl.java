package de.unibremen.cs.swp.bokerfi.service;

import de.unibremen.cs.swp.bokerfi.model.Person;
import org.springframework.stereotype.Service;
import lombok.extern.slf4j.Slf4j; // Optional für Logging

import java.util.ArrayList;
import java.util.List;

@Service // <-- Das ist der Zauberspruch für Spring
@Slf4j   // Erlaubt log.info() Ausgaben
class PersonServiceImpl implements PersonService {

    // Simuliert erst mal eine Datenbank im Arbeitsspeicher
    private final List<Person> personDB = new ArrayList<>();

    @Override
    public void createPerson(Person person) {
        log.info("Service: Speichere Person {}", person.getEmail());
        // Hier würde später der Aufruf an die Persistence-Schicht kommen
        personDB.add(person);
    }

    @Override
    public List<Person> getAllPersons() {
        log.info("Service: Rufe alle Personen ab");
        return new ArrayList<>(personDB);
    }
}