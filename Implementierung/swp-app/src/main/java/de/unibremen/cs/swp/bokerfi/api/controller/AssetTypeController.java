package de.unibremen.cs.swp.bokerfi.api.controller;

import de.unibremen.cs.swp.bokerfi.dto.*;
import de.unibremen.cs.swp.bokerfi.service.*;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/v1/assets/types")
public class AssetTypeController {

    private final AssetTypeService assetTypeService;
    private final AssetTypeCreateService assetTypeCreateService;
    private final AssetTypeDeleteService assetTypeDeleteService;
    private final AssetTypeUpdateService assetTypeUpdateService;

    public AssetTypeController(
            AssetTypeService assetTypeService,
            AssetTypeCreateService assetTypeCreateService,
            AssetTypeDeleteService assetTypeDeleteService,
            AssetTypeUpdateService assetTypeUpdateService
    ) {
        this.assetTypeService = assetTypeService;
        this.assetTypeCreateService = assetTypeCreateService;
        this.assetTypeDeleteService = assetTypeDeleteService;
        this.assetTypeUpdateService = assetTypeUpdateService;
    }

    @GetMapping
    public List<AssetTypeDTO> listAssetTypes(Pageable pageable) {
        return assetTypeService.findAll(null, pageable);
    }

    @PostMapping
    public ResponseEntity<AssetTypeDTO> createAssetType(@Valid @RequestBody AssetTypeCreateDTO dto) {
        AssetTypeDTO saved = assetTypeCreateService.create(dto);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{uuid}")
                .buildAndExpand(saved.uuid())
                .toUri();

        return ResponseEntity.created(location).body(saved);
    }

    @GetMapping("/{uuid}")
    public ResponseEntity<AssetTypeDTO> getAssetTypeByUuid(@PathVariable long uuid) {
        VersionedDTO<AssetTypeDTO> versioned = assetTypeService.findByUuid(uuid);
        return ResponseEntity.ok().eTag("\"" + versioned.getVersion() + "\"").body(versioned.getDto());
    }

    @DeleteMapping("/{uuid}")
    public ResponseEntity<Void> deleteAssetType(@PathVariable long uuid) {
        assetTypeDeleteService.delete(uuid);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{uuid}")
    public ResponseEntity<AssetTypeDTO> updateAssetTypePatch(@PathVariable long uuid,
                                                             @RequestBody @Valid AssetTypeUpdateDTO dto,
                                                             @RequestHeader(value = "If-Match", required = false) String ifMatch) {
        VersionedDTO<AssetTypeDTO> updated = assetTypeUpdateService.applyUpdate(dto, uuid, ifMatch);
        return ResponseEntity.ok().eTag("\"" + updated.getVersion() + "\"").body(updated.getDto());
    }

    @PutMapping("/{uuid}")
    public ResponseEntity<AssetTypeDTO> updateAssetTypePut(@PathVariable long uuid,
                                                           @RequestBody @Valid AssetTypeUpdateDTO dto,
                                                           @RequestHeader(value = "If-Match", required = false) String ifMatch) {
        VersionedDTO<AssetTypeDTO> updated = assetTypeUpdateService.applyUpdate(dto, uuid, ifMatch);
        return ResponseEntity.ok().eTag("\"" + updated.getVersion() + "\"").body(updated.getDto());
    }
}
