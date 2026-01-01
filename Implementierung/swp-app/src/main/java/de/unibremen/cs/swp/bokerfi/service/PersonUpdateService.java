package de.unibremen.cs.swp.bokerfi.service;

import de.unibremen.cs.swp.bokerfi.dto.PersonDTO;
import de.unibremen.cs.swp.bokerfi.dto.PersonUpdateDTO;
import de.unibremen.cs.swp.bokerfi.mapper.PersonMapper;
import de.unibremen.cs.swp.bokerfi.mapper.PersonUpdateMapper;
import de.unibremen.cs.swp.bokerfi.model.Person;
import de.unibremen.cs.swp.bokerfi.persistence.PersonRepository;
import de.unibremen.cs.swp.bokerfi.service.exception.BokerfiException;
import org.springframework.stereotype.Service;
import de.unibremen.cs.swp.bokerfi.service.exception.BokerfiException;
import de.unibremen.cs.swp.bokerfi.service.error.BokerfiErrorCode;

import java.util.Optional;

@Service
public class PersonUpdateService {
    private final PersonRepository repository;
    private final PersonUpdateMapper mapper;
    private final PersonMapper personMapper;
    public PersonUpdateService(final PersonRepository personRepository,
                               final PersonUpdateMapper personUpdateMapper,
                               final PersonMapper pPersonMapper) {
        repository = personRepository;
        mapper = personUpdateMapper;
        personMapper = pPersonMapper;

    }
    public PersonDTO applyUpdate(PersonUpdateDTO personUpdateDTO, Long uuid) {

        Optional<Person> optionalPerson = repository.findByUuid(uuid);

        if (optionalPerson.isPresent()) {
            Person person = optionalPerson.get();

            mapper.applyUpdate(personUpdateDTO, person);

            Person savedPerson = repository.save(person);

            return personMapper.toDto(savedPerson);
        } else {
            throw new BokerfiException(BokerfiErrorCode.ENTITY_DOES_NOT_EXIST);
        }
    }
}