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

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class PersonCreateService extends BaseCreateService<Person, PersonCreateDTO, PersonDTO, PersonRepository> {

    private static final Logger log = LoggerFactory.getLogger(PersonCreateService.class);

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
        if (entity.getRole() == null)
            entity.setRole(UserRole.EMPLOYEE);
        return entity;
    }

    protected void validate(Person entity, PersonCreateDTO createDto) {
        log.info("DEBUG: Validating Person Email: {}", createDto.email());

        if (repository.existsByEmailIgnoreCase(createDto.email())) {
            log.warn("DEBUG: Email {} already exists (case-insensitive check)", createDto.email());
            throw new BokerfiException(BokerfiErrorCode.EMAIL_ALREADY_EXISTS);
        }
    }

    @Override
    @org.springframework.transaction.annotation.Transactional
    public synchronized PersonDTO create(PersonCreateDTO createDto) {
        PersonDTO dto = super.create(createDto);
        repository.flush(); // Force DB constraint check
        return dto;
    }
}