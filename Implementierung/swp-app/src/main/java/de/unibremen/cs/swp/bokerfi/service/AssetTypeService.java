package de.unibremen.cs.swp.bokerfi.service;

import de.unibremen.cs.swp.bokerfi.dto.AssetTypeDTO;
import de.unibremen.cs.swp.bokerfi.dto.VersionedDTO;
import de.unibremen.cs.swp.bokerfi.mapper.AssetTypeMapper;
import de.unibremen.cs.swp.bokerfi.model.AssetType;
import de.unibremen.cs.swp.bokerfi.persistence.AssetTypeRepository;
import de.unibremen.cs.swp.bokerfi.service.base.BaseService;
import de.unibremen.cs.swp.bokerfi.service.exception.BokerfiException;
import de.unibremen.cs.swp.bokerfi.service.error.BokerfiErrorCode;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AssetTypeService extends BaseService<AssetType, AssetTypeDTO, AssetTypeRepository> {

    public AssetTypeService(AssetTypeRepository repository, AssetTypeMapper mapper) {
        super(repository, mapper);
    }

    @Override
    protected Sort getDefaultSort() {
        return Sort.by("name");
    }

    @Transactional(readOnly = true)
    public List<AssetTypeDTO> findAll(Specification<AssetType> spec, Pageable pageable) {
        return mapper.toDtoList(repository.findAll(spec, pageable).getContent());
    }

    /**
     * ✅ NEU: Für Controller/Tests: GET /v1/assets/types/{id}
     * Arbeitet bewusst mit DB-ID (Primärschlüssel), nicht mit uuid.
     */
    @Transactional(readOnly = true)
    public VersionedDTO<AssetTypeDTO> findById(Long id) {
        AssetType entity = repository.findById(id)
                .orElseThrow(() -> new BokerfiException(BokerfiErrorCode.ENTITY_DOES_NOT_EXIST));

        AssetTypeDTO dto = mapper.toDto(entity);
        return new VersionedDTO<>(dto, entity.getVersion());
    }
}
