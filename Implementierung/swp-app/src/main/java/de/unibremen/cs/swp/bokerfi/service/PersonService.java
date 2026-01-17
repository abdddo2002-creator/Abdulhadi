package de.unibremen.cs.swp.bokerfi.service;

import de.unibremen.cs.swp.bokerfi.dto.PersonDTO;
import de.unibremen.cs.swp.bokerfi.dto.VersionedDTO;
import de.unibremen.cs.swp.bokerfi.mapper.PersonMapper;
import de.unibremen.cs.swp.bokerfi.model.Person;
import de.unibremen.cs.swp.bokerfi.persistence.PersonRepository;
import de.unibremen.cs.swp.bokerfi.service.base.BaseService;
import org.springframework.stereotype.Service;

import java.util.Optional;

import static de.unibremen.cs.swp.bokerfi.service.error.BokerfiErrorCode.ENTITY_DOES_NOT_EXIST;

@Service
public class PersonService extends BaseService<Person, PersonDTO, PersonRepository> {

    /**
     * Erzeugt einen neuen Service.
     * Die Abhängigkeiten werden an den BaseService weitergereicht.
     *
     * @param repository Das Repository für Personen.
     * @param mapper     Der Mapper für die Umwandlung in DTOs.
     */
    public PersonService(PersonRepository repository, PersonMapper mapper) {
        super(repository, mapper);
    }

    /**
     * Sucht eine Person anhand der E-Mail.
     * Diese Methode ist spezifisch für Personen und nicht im BaseService enthalten.
     *
     * @param email Die E-Mail-Adresse.
     * @return Ein Optional mit dem PersonDTO, falls gefunden.
     */
    public Optional<PersonDTO> findByEmail(String email) {
        // Wir nutzen die Repository-Methode und mappen das Ergebnis direkt in ein DTO
        return repository.findByEmail(email)
                .map(mapper::toDto);
    }
    public VersionedDTO<DTO> findByUuid(long uuid) {
        final Optional<E> optionalEntity = repository.findByUuid(uuid);

        if (optionalEntity.isEmpty()) {
            throw new BokeriException(ENTITY_DOES_NOT_EXIST);
        } else {
            final DTO dto = mapper.toDto(optionalEntity.get());
            final VersionedDTO<DTO> versionedDTO =
                    new VersionedDTO<>(dto, optionalEntity.get().getVersion());

            return versionedDTO;
        }
    }

    // HINWEIS:
    // findAll() und findByUuid() müssen hier nicht mehr stehen.
    // Sie werden automatisch vom BaseService bereitgestellt!

    // createPerson() wurde entfernt, da dies nun der PersonCreateService übernimmt.
}
