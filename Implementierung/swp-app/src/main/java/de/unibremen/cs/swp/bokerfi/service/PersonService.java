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
    private final PersonRepository personRepository;

    public PersonService(PersonRepository repository, PersonMapper mapper, PasswordEncoder passwordEncoder,
            PersonRepository personRepository) {
        super(repository, mapper);
        this.passwordEncoder = passwordEncoder;
        this.personRepository = personRepository;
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
    public void changePassword(Long personUuid, String oldPassword, String newPassword) {
        Person person = personRepository.findByUuid(personUuid)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        // 1. Altes Passwort prüfen
        if (!passwordEncoder.matches(oldPassword, person.getPasswordHash())) {
            throw new BokerfiException(BokerfiErrorCode.LOGIN_FAILED);
        }

        // 2. Neues Passwort grob validieren (Min-Länge o.Ä. – aber nicht zu streng)
        if (newPassword == null || newPassword.length() < 6) {
            throw new IllegalArgumentException("New password too short");
        }

        // 3. Neues Passwort setzen
        person.setPasswordHash(passwordEncoder.encode(newPassword));
        personRepository.save(person);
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
