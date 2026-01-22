package de.unibremen.cs.swp.bokerfi.service;

import de.unibremen.cs.swp.bokerfi.model.Person;
import de.unibremen.cs.swp.bokerfi.model.UserRole; // WICHTIG: Importieren
import de.unibremen.cs.swp.bokerfi.persistence.PersonRepository;
import de.unibremen.cs.swp.bokerfi.service.error.BokerfiErrorCode;
import de.unibremen.cs.swp.bokerfi.service.exception.BokerfiException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class PersonDeleteService {

    private final PersonRepository repository;

    public PersonDeleteService(PersonRepository repository) {
        this.repository = repository;
    }

    /**
     * Löscht eine Person, aber NUR, wenn der Aufrufer ein Admin ist.
     *
     * @param uuidToDelete Die UUID der Person, die gelöscht werden soll.
     * @param adminUuid    Die UUID des Nutzers, der die Löschung beantragt (muss Admin sein).
     */
    @Transactional
    public void deletePerson(Long uuidToDelete, Long adminUuid) {

        // 1. Prüfen, ob der Aufrufer überhaupt existiert
        Person requestingUser = repository.findByUuid(adminUuid)
                .orElseThrow(() -> new BokerfiException(BokerfiErrorCode.ENTITY_DOES_NOT_EXIST)); // Oder AUTH_ERROR

        // 2. Prüfen, ob der Aufrufer Admin-Rechte hat
        if (requestingUser.getRole() != UserRole.ADMIN) {
            // Du musst evtl. ACCESS_DENIED noch in BokerfiErrorCode Enum hinzufügen (Status 403)
            throw new BokerfiException(BokerfiErrorCode.ACCESS_DENIED);
        }

        // 3. Prüfen, ob das zu löschende Ziel existiert
        Optional<Person> targetPerson = repository.findByUuid(uuidToDelete);

        if (targetPerson.isPresent()) {
            // 4. Löschen durchführen
            repository.deleteByUuid(uuidToDelete);
        } else {
            throw new BokerfiException(BokerfiErrorCode.ENTITY_DOES_NOT_EXIST);
        }
    }
}
