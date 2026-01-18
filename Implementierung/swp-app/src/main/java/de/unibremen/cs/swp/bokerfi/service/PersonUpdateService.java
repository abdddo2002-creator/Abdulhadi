package de.unibremen.cs.swp.bokerfi.service;

import de.unibremen.cs.swp.bokerfi.dto.PersonDTO;
import de.unibremen.cs.swp.bokerfi.dto.PersonUpdateDTO;
import de.unibremen.cs.swp.bokerfi.mapper.PersonMapper;
import de.unibremen.cs.swp.bokerfi.mapper.PersonUpdateMapper;
import de.unibremen.cs.swp.bokerfi.model.Person;
import de.unibremen.cs.swp.bokerfi.persistence.PersonRepository;
import de.unibremen.cs.swp.bokerfi.service.base.BaseUpdateService;
import org.springframework.stereotype.Service;

@Service
public class PersonUpdateService extends BaseUpdateService<Person, PersonUpdateDTO, PersonDTO, PersonRepository> {

    public PersonUpdateService(PersonRepository repository,
                               PersonUpdateMapper updateMapper, // Du brauchst einen Mapper für UpdateDTO -> Person
                               PersonMapper responseMapper) {   // Und einen für Person -> PersonDTO
        super(repository, updateMapper, responseMapper);
    }

    // applyUpdate() wird jetzt geerbt! Du musst hier nichts mehr schreiben.
}