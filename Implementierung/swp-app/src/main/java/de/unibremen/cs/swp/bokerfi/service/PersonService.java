package de.unibremen.cs.swp.bokerfi.service;

import de.unibremen.cs.swp.bokerfi.model.Person;
import de.unibremen.cs.swp.bokerfi.persistence.PersonRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PersonService {
    /**
 * Das Repository für die Personen.
 */
    private final PersonRepository personRepository;


/**
 * Erzeugt einen neuen Service mit dem gegebenen Repository.
 *
 * @param pPersonRepository Das Repository für Personen.
 */
        public PersonService(PersonRepository pPersonRepository) {
        personRepository =  new PersonRepository();
         }

 /**
 * Gibt eine Liste mit allen Personen im Datenbestand zurück
 * @return Eine Liste mit allen Personen im Datenbestand.
 */
        public List<Person> findAll() {
        return personRepository.findAll();
        }

 /**
 * Fügt dem Datenbestand eine neue Person hinzu.
  * @param person Die hinzuzufügende Person.
 */
 public void createPerson(final Person person) {
        personRepository.save(person);
        }
}
