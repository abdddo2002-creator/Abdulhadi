package de.unibremen.cs.swp.bokerfi.service;

import de.unibremen.cs.swp.bokerfi.dto.AssetDTO;
import de.unibremen.cs.swp.bokerfi.mapper.AssetMapper;
import de.unibremen.cs.swp.bokerfi.model.Asset;
import de.unibremen.cs.swp.bokerfi.persistence.AssetRepository;
import de.unibremen.cs.swp.bokerfi.service.base.BaseService;
import org.springframework.stereotype.Service;

@Service
public class AssetService extends BaseService<Asset, AssetDTO, AssetRepository> {

    public AssetService(AssetRepository repository, AssetMapper mapper) {
        super(repository, mapper);
    }

    @Override
    protected org.springframework.data.domain.Sort getDefaultSort() {
        return org.springframework.data.domain.Sort.by("name");
    }

    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public java.util.List<AssetDTO> findAll(org.springframework.data.jpa.domain.Specification<Asset> spec,
            org.springframework.data.domain.Pageable pageable) {
        return mapper.toDtoList(repository.findAll(spec, pageable).getContent());
    }

    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public de.unibremen.cs.swp.bokerfi.dto.VersionedDTO<AssetDTO> findById(Long id) {
        Asset entity = repository.findById(id)
                .orElseThrow(() -> new de.unibremen.cs.swp.bokerfi.service.exception.BokerfiException(
                        de.unibremen.cs.swp.bokerfi.service.error.BokerfiErrorCode.ENTITY_DOES_NOT_EXIST));

        return new de.unibremen.cs.swp.bokerfi.dto.VersionedDTO<>(mapper.toDto(entity), entity.getVersion());
    }

    @org.springframework.transaction.annotation.Transactional
    public void deleteById(Long id) {
        if (!repository.existsById(id)) {
            throw new de.unibremen.cs.swp.bokerfi.service.exception.BokerfiException(
                    de.unibremen.cs.swp.bokerfi.service.error.BokerfiErrorCode.ENTITY_DOES_NOT_EXIST);
        }
        repository.deleteById(id);
    }
}
