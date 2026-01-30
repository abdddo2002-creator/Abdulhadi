package de.unibremen.cs.swp.bokerfi.service;

import de.unibremen.cs.swp.bokerfi.model.Person;
import de.unibremen.cs.swp.bokerfi.model.UserRole;
import de.unibremen.cs.swp.bokerfi.persistence.AssetTypeRepository;
import de.unibremen.cs.swp.bokerfi.persistence.PersonRepository;
import de.unibremen.cs.swp.bokerfi.service.base.BaseDeleteService;
import de.unibremen.cs.swp.bokerfi.service.error.BokerfiErrorCode;
import de.unibremen.cs.swp.bokerfi.service.exception.BokerfiException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
public class AssetTypeDeleteService
        extends BaseDeleteService<de.unibremen.cs.swp.bokerfi.model.AssetType, AssetTypeRepository> {

    private final PersonRepository personRepository;

    public AssetTypeDeleteService(AssetTypeRepository repository, PersonRepository personRepository) {
        super(repository);
        this.personRepository = personRepository;
    }

    @Transactional
    public void delete(Long uuid, Long adminUuid) {
        if (adminUuid == null) {
            throw new BokerfiException(BokerfiErrorCode.ACCESS_DENIED);
        }
        Person admin = personRepository.findByUuid(adminUuid)
                .orElseThrow(() -> new BokerfiException(BokerfiErrorCode.ACCESS_DENIED));

        if (admin.getRole() != UserRole.ADMIN) {
            throw new BokerfiException(BokerfiErrorCode.ACCESS_DENIED);
        }

        super.delete(uuid);
    }
}
