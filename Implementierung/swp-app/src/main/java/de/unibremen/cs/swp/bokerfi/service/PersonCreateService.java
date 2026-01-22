package de.unibremen.cs.swp.bokerfi.service;

import de.unibremen.cs.swp.bokerfi.dto.PersonCreateDTO;
import de.unibremen.cs.swp.bokerfi.dto.PersonDTO;
import de.unibremen.cs.swp.bokerfi.mapper.PersonCreateMapper;
import de.unibremen.cs.swp.bokerfi.mapper.PersonMapper;
import de.unibremen.cs.swp.bokerfi.model.Person;
import de.unibremen.cs.swp.bokerfi.model.UserRole;
import de.unibremen.cs.swp.bokerfi.persistence.PersonRepository;
import de.unibremen.cs.swp.bokerfi.service.base.BaseCreateService;
import de.unibremen.cs.swp.bokerfi.service.error.BokerfiErrorCode;
import de.unibremen.cs.swp.bokerfi.service.exception.BokerfiException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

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
        String encoded = passwordEncoder.encode(entity.getPasswordHash());
        entity.setPasswordHash(encoded);
        if (entity.getRole() == null) entity.setRole(UserRole.USER);
        return entity;
    }

    @Override
    protected void validate(Person entity, PersonCreateDTO createDto) {
        if (repository.findByEmail(createDto.email()).isPresent()) {
            throw new BokerfiException(BokerfiErrorCode.EMAIL_ALREADY_EXISTS);
        }
    }
}