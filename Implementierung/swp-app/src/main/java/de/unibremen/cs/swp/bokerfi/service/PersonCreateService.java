package de.unibremen.cs.swp.bokerfi.service;

import de.unibremen.cs.swp.bokerfi.dto.PersonCreateDTO;
import de.unibremen.cs.swp.bokerfi.dto.PersonDTO; // NEU: Import für Rückgabetyp
import de.unibremen.cs.swp.bokerfi.mapper.PersonCreateMapper;
import de.unibremen.cs.swp.bokerfi.mapper.PersonMapper; // NEU: Import für den Response-Mapper
import de.unibremen.cs.swp.bokerfi.model.Person;
import de.unibremen.cs.swp.bokerfi.persistence.PersonRepository;
import de.unibremen.cs.swp.bokerfi.service.base.BaseCreateService;
import de.unibremen.cs.swp.bokerfi.service.error.BokerfiErrorCode;
import de.unibremen.cs.swp.bokerfi.service.exception.BokerfiException;
import org.springframework.stereotype.Service;

import java.util.Optional; // NEU: Für findByEmail
@Service
public class PersonCreateService extends BaseCreateService<Person, PersonCreateDTO, PersonDTO, PersonRepository> {

    public PersonCreateService(PersonRepository repository,
                               PersonCreateMapper createMapper,
                               PersonMapper responseMapper) {
        super(repository, createMapper, responseMapper);
    }

    // Wir müssen create() NICHT mehr schreiben! Sie ist im BaseCreateService.
    // Wir implementieren nur die Validierungs-Logik im Hook:

    @Override
    protected void validate(Person entity, PersonCreateDTO createDto) {
        if (repository.findByEmail(createDto.email()).isPresent()) {
            throw new BokerfiException(BokerfiErrorCode.EMAIL_ALREADY_EXISTS);
        }
    }
}