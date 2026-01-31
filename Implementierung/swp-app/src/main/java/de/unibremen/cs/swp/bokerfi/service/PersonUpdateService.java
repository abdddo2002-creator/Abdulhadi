package de.unibremen.cs.swp.bokerfi.service;

import de.unibremen.cs.swp.bokerfi.dto.PersonDTO;
import de.unibremen.cs.swp.bokerfi.dto.PersonUpdateDTO;
import de.unibremen.cs.swp.bokerfi.mapper.PersonMapper;
import de.unibremen.cs.swp.bokerfi.mapper.PersonUpdateMapper;
import de.unibremen.cs.swp.bokerfi.model.Person;
import de.unibremen.cs.swp.bokerfi.persistence.PersonRepository;
import de.unibremen.cs.swp.bokerfi.service.base.BaseUpdateService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class PersonUpdateService extends BaseUpdateService<Person, PersonUpdateDTO, PersonDTO, PersonRepository> {

    private final PasswordEncoder passwordEncoder;

    public PersonUpdateService(PersonRepository repository,
            PersonUpdateMapper updateMapper,
            PersonMapper responseMapper,
            PasswordEncoder passwordEncoder) {
        super(repository, updateMapper, responseMapper);
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    protected void validate(Person entity, PersonUpdateDTO updateDto) {
        if (updateDto.password() != null && !updateDto.password().isBlank()) {
            entity.setPasswordHash(passwordEncoder.encode(updateDto.password()));
        }
        if (updateDto.email() != null && !updateDto.email().equalsIgnoreCase(entity.getEmail())) {
            boolean exists = repository.existsByEmailIgnoreCase(updateDto.email());
            org.slf4j.LoggerFactory.getLogger(PersonUpdateService.class)
                    .info("DEBUG: Checking email duplication for '{}': exists={}", updateDto.email(), exists);
            if (exists) {
                throw new de.unibremen.cs.swp.bokerfi.service.exception.BokerfiException(
                        de.unibremen.cs.swp.bokerfi.service.error.BokerfiErrorCode.EMAIL_ALREADY_EXISTS);
            }
        }
    }

}