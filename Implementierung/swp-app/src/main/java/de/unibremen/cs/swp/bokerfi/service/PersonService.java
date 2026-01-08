package de.unibremen.cs.swp.bokerfi.service;

import de.unibremen.cs.swp.bokerfi.dto.PersonCreateDTO;
import de.unibremen.cs.swp.bokerfi.mapper.PersonCreateMapper;
import de.unibremen.cs.swp.bokerfi.model.Person;
import de.unibremen.cs.swp.bokerfi.persistence.PersonRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PersonService {
    /**
 * Das Repository für die Personen.
 */
    private final PersonRepository personRepository;
    private final PersonUpdateService personUpdateService;
    private final PersonCreateMapper mapper;
/**
 * Erzeugt einen neuen Service mit dem gegebenen Repository.
 *
 * @param pPersonRepository Das Repository für Personen.
 */
        public PersonService(PersonRepository pPersonRepository, PersonUpdateService personUpdateService, PersonCreateMapper pMapper) {
        this.personRepository =  pPersonRepository;
            this.personUpdateService = personUpdateService;
            this.mapper = pMapper;
         }

 /**
 * Gibt eine Liste mit allen Personen im Datenbestand zurück
 * @return Eine Liste mit allen Personen im Datenbestand.
 */
        public List<Person> findAll() {
        return personRepository.findAll();
        }

    public Optional<Person> findByEmail(String email) {
        return personRepository.findByEmail(email);
    }

    /**
     * Fügt dem Datenbestand eine neue Person hinzu und gibt das gespeicherte Objekt zurück.
     * @return Die gespeicherte Person (inklusive generierter ID/UUID).
     */
    public Person createPerson(final PersonCreateDTO personCreateDTO) {
        // Wandelt DTO in Entity um und ignoriert dabei id/uuid
        return personRepository.save(mapper.toEntity(personCreateDTO));
    }
}
