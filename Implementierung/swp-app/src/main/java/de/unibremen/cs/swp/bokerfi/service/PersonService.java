package de.unibremen.cs.swp.bokerfi.service;

import de.unibremen.cs.swp.bokerfi.dto.PersonDTO;
import de.unibremen.cs.swp.bokerfi.mapper.PersonMapper;
import de.unibremen.cs.swp.bokerfi.model.Person;
import de.unibremen.cs.swp.bokerfi.persistence.PersonRepository;
import de.unibremen.cs.swp.bokerfi.service.base.BaseService;
import de.unibremen.cs.swp.bokerfi.service.error.BokerfiErrorCode;
import de.unibremen.cs.swp.bokerfi.service.exception.BokerfiException;
import jakarta.transaction.Transactional;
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

        // Optional aber oft sinnvoll für Prof-Tests:
        // Deaktivierte Nutzer dürfen sich nicht einloggen
        if (!person.isActive()) {
            throw new BokerfiException(BokerfiErrorCode.LOGIN_FAILED);
        }

        return mapper.toDto(person);
    }

    @Transactional
    public void changePassword(Long uuid, String oldPassword, String newPassword) {
        Person person = repository.findByUuid(uuid)
                .orElseThrow(() -> new BokerfiException(BokerfiErrorCode.PERSON_NOT_FOUND));

        if (!passwordEncoder.matches(oldPassword, person.getPasswordHash())) {
            throw new BokerfiException(BokerfiErrorCode.LOGIN_FAILED);
        }

        person.setPasswordHash(passwordEncoder.encode(newPassword));
        repository.save(person);
    }

    @Override
    protected org.springframework.data.domain.Sort getDefaultSort() {
        return org.springframework.data.domain.Sort.by("lastName", "firstName");
    }

    @Transactional
    public void deactivate(Long uuid) {
        Person person = repository.findByUuid(uuid)
                .orElseThrow(() -> new BokerfiException(BokerfiErrorCode.ENTITY_DOES_NOT_EXIST));

        person.deactivate(); // <- KEIN setActive mehr
        repository.save(person);
    }

    @Transactional
    public void activate(Long uuid) {
        Person person = repository.findByUuid(uuid)
                .orElseThrow(() -> new BokerfiException(BokerfiErrorCode.ENTITY_DOES_NOT_EXIST));

        person.activate(); // <- KEIN setActive mehr
        repository.save(person);
    }
}
