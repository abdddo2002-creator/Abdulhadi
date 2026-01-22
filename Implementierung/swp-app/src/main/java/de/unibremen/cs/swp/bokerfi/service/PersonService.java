package de.unibremen.cs.swp.bokerfi.service;

import de.unibremen.cs.swp.bokerfi.dto.PersonDTO;
import de.unibremen.cs.swp.bokerfi.mapper.PersonMapper;
import de.unibremen.cs.swp.bokerfi.model.Person;
import de.unibremen.cs.swp.bokerfi.persistence.PersonRepository;
import de.unibremen.cs.swp.bokerfi.service.base.BaseService;
import de.unibremen.cs.swp.bokerfi.service.error.BokerfiErrorCode;
import de.unibremen.cs.swp.bokerfi.service.exception.BokerfiException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class PersonService extends BaseService<Person, PersonDTO, PersonRepository> {

    private final PasswordEncoder passwordEncoder;

    public PersonService(PersonRepository repository, PersonMapper mapper, PasswordEncoder passwordEncoder) {
        super(repository, mapper);
        this.passwordEncoder = passwordEncoder;
    }

    public Optional<PersonDTO> findByEmail(String email) {
        return repository.findByEmail(email).map(mapper::toDto);
    }

    public PersonDTO login(String email, String rawPassword) {
        Person person = repository.findByEmail(email)
                .orElseThrow(() -> new BokerfiException(BokerfiErrorCode.LOGIN_FAILED));

        if (!passwordEncoder.matches(rawPassword, person.getPasswordHash())) {
            throw new BokerfiException(BokerfiErrorCode.LOGIN_FAILED);
        }
        return mapper.toDto(person);
    }
}