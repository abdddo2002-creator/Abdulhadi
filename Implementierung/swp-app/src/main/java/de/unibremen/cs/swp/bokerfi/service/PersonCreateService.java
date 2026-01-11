package de.unibremen.cs.swp.bokerfi.service;

import de.unibremen.cs.swp.bokerfi.dto.PersonCreateDTO;
import de.unibremen.cs.swp.bokerfi.dto.PersonDTO; // NEU: Import für Rückgabetyp
import de.unibremen.cs.swp.bokerfi.mapper.PersonCreateMapper;
import de.unibremen.cs.swp.bokerfi.mapper.PersonMapper; // NEU: Import für den Response-Mapper
import de.unibremen.cs.swp.bokerfi.model.Person;
import de.unibremen.cs.swp.bokerfi.persistence.PersonRepository;
import de.unibremen.cs.swp.bokerfi.service.error.BokerfiErrorCode;
import de.unibremen.cs.swp.bokerfi.service.exception.BokerfiException;
import org.springframework.stereotype.Service;

import java.util.Optional; // NEU: Für findByEmail

@Service
public class PersonCreateService {

    private final PersonRepository repository;
    private final PersonCreateMapper mapper;

    // NEU: Dieser Mapper wird benötigt, um die gespeicherte Person zurück in ein DTO zu wandeln
    private final PersonMapper responseMapper;

    // GEÄNDERT: Konstruktor um responseMapper erweitert
    public PersonCreateService(PersonRepository pRepository,
                               PersonCreateMapper pMapper,
                               PersonMapper responseMapper) {
        this.repository = pRepository;
        this.mapper = pMapper;
        this.responseMapper = responseMapper; // NEU
    }

    // GEÄNDERT: Rückgabetyp ist jetzt PersonDTO (statt Person)
    public PersonDTO createPerson(final PersonCreateDTO personCreateDTO) {

        // NEU: Logik laut Übungsblatt (Prüfung ob Email existiert)
        final Optional<Person> optionalPerson =
                repository.findByEmail(personCreateDTO.email());

        if (optionalPerson.isPresent()) {
            // TODO: Hier musst du deine spezifische Exception werfen (z.B. BokerfiException)
            // Laut Übungsblatt: throw new BokerfiException(EMAIL_ALREADY_EXISTS);
            throw new BokerfiException(BokerfiErrorCode.EMAIL_ALREADY_EXISTS);
        }

        // Speichern der Person
        final Person person = repository.save(mapper.toEntity(personCreateDTO));

        // GEÄNDERT: Umwandlung in DTO und Rückgabe
        return responseMapper.toDto(person);
    }
}