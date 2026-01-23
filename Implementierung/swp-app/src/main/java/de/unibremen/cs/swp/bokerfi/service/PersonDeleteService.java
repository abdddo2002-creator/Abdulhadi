package de.unibremen.cs.swp.bokerfi.service;

import de.unibremen.cs.swp.bokerfi.model.Person;
import de.unibremen.cs.swp.bokerfi.model.UserRole;
import de.unibremen.cs.swp.bokerfi.persistence.PersonRepository;
import de.unibremen.cs.swp.bokerfi.service.base.BaseDeleteService;
import de.unibremen.cs.swp.bokerfi.service.error.BokerfiErrorCode;
import de.unibremen.cs.swp.bokerfi.service.exception.BokerfiException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PersonDeleteService extends BaseDeleteService<Person, PersonRepository> {

    public PersonDeleteService(PersonRepository repository) {
        super(repository);
    }

    @Transactional
    public void deletePerson(Long uuidToDelete, Long requestingUserUuid) {
        // 1. Berechtigungs-Prüfung (Wer löscht wen?)
        Person requestingUser = repository.findByUuid(requestingUserUuid)
                .orElseThrow(() -> new BokerfiException(BokerfiErrorCode.ENTITY_DOES_NOT_EXIST));

        boolean isSelfDelete = uuidToDelete.equals(requestingUserUuid);
        boolean isAdmin = requestingUser.getRole() == UserRole.ADMIN;

        if (!isAdmin && !isSelfDelete) {
            throw new BokerfiException(BokerfiErrorCode.ACCESS_DENIED);
        }

        // 2. Aufruf der generischen Lösch-Logik (ruft intern preDelete auf)
        super.delete(uuidToDelete);
    }

    @Override
    protected void preDelete(Person personToDelete) {
        // Hier kommt die spezielle Regel für Admins rein
        if (personToDelete.getRole() == UserRole.ADMIN) {
            long adminCount = repository.findAll().stream()
                    .filter(p -> p.getRole() == UserRole.ADMIN)
                    .count();

            if (adminCount <= 1) {
                throw new RuntimeException("Der letzte Admin darf nicht gelöscht werden!");
            }
        }
    }
}