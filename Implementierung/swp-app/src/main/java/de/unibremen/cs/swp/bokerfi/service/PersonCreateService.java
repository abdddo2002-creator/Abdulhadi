package de.unibremen.cs.swp.bokerfi.service;

import de.unibremen.cs.swp.bokerfi.dto.PersonCreateDTO;
import de.unibremen.cs.swp.bokerfi.dto.PersonDTO; // NEU: Import für Rückgabetyp
import de.unibremen.cs.swp.bokerfi.mapper.PersonCreateMapper;
import de.unibremen.cs.swp.bokerfi.mapper.PersonMapper; // NEU: Import für den Response-Mapper
import de.unibremen.cs.swp.bokerfi.model.Person;
import de.unibremen.cs.swp.bokerfi.model.UserRole;
import de.unibremen.cs.swp.bokerfi.persistence.PersonRepository;
import de.unibremen.cs.swp.bokerfi.service.base.BaseCreateService;
import de.unibremen.cs.swp.bokerfi.service.error.BokerfiErrorCode;
import de.unibremen.cs.swp.bokerfi.service.exception.BokerfiException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional; // NEU: Für findByEmail
@Service
public class PersonCreateService extends BaseCreateService<Person, PersonCreateDTO, PersonDTO, PersonRepository> {
    private final PasswordEncoder passwordEncoder;
    public PersonCreateService(PersonRepository repository,
                               PersonCreateMapper createMapper,
                               PersonMapper responseMapper,
                               PasswordEncoder passwordEncoder) {
        super(repository, createMapper, responseMapper);
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    protected Person beforeSave(Person entity) {
        // Wir nehmen das Klartext-Passwort, das der Mapper gesetzt hat (ACHTUNG: siehe Mapper unten)
        // und ersetzen es durch den Hash.
        String rawPassword = entity.getPasswordHash();
        String encodedPassword = passwordEncoder.encode(rawPassword);
        entity.setPasswordHash(encodedPassword);

        // Standard-Rolle setzen, falls null
        if (entity.getRole() == null) {
            entity.setRole(UserRole.USER);
        }
        return entity;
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