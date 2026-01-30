package de.unibremen.cs.swp.bokerfi.api.controller;

import de.unibremen.cs.swp.bokerfi.dto.*;
import de.unibremen.cs.swp.bokerfi.model.AssetStatus;
import de.unibremen.cs.swp.bokerfi.service.*;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/v1/assets")
public class AssetController {

    private final AssetService assetService;
    private final AssetCreateService assetCreateService;
    private final AssetDeleteService assetDeleteService;
    private final AssetUpdateService assetUpdateService;

    public AssetController(AssetService assetService,
                           AssetCreateService assetCreateService,
                           AssetDeleteService assetDeleteService,
                           AssetUpdateService assetUpdateService) {
        this.assetService = assetService;
        this.assetCreateService = assetCreateService;
        this.assetDeleteService = assetDeleteService;
        this.assetUpdateService = assetUpdateService;
    }

    @GetMapping
    public List<AssetDTO> listAssets(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long assetTypeUuid,
            @RequestParam(required = false) Long locationUuid,
            @RequestParam(required = false) Long assigneeUuid,
            @RequestParam(required = false) AssetStatus status,
            @RequestParam(required = false) Boolean isActive,
            @RequestParam(required = false) Boolean isOverdue,
            Pageable pageable
    ) {
        var spec = AssetSpecification.withFilter(search, assetTypeUuid, locationUuid, assigneeUuid, status, isActive, isOverdue);
        return assetService.findAll(spec, pageable);
    }

    @PostMapping
    public ResponseEntity<AssetDTO> createAsset(@Valid @RequestBody AssetCreateDTO dto) {
        AssetDTO saved = assetCreateService.create(dto);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{uuid}")
                .buildAndExpand(saved.uuid())
                .toUri();

        return ResponseEntity.created(location).body(saved);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AssetDTO> getAssetById(@PathVariable Long id) {
        VersionedDTO<AssetDTO> v = assetService.findById(id);
        return ResponseEntity.ok().eTag("\"" + v.getVersion() + "\"").body(v.getDto());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAsset(@PathVariable Long id) {
        assetService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{uuid}")
    public ResponseEntity<AssetDTO> updateAssetPatch(@PathVariable long uuid,
                                                     @RequestBody @Valid AssetUpdateDTO dto,
                                                     @RequestHeader(value = "If-Match", required = false) String ifMatch) {
        VersionedDTO<AssetDTO> updated = assetUpdateService.applyUpdate(dto, uuid, ifMatch);
        return ResponseEntity.ok().eTag("\"" + updated.getVersion() + "\"").body(updated.getDto());
    }

    @PutMapping("/{uuid}")
    public ResponseEntity<AssetDTO> updateAssetPut(@PathVariable long uuid,
                                                   @RequestBody @Valid AssetUpdateDTO dto,
                                                   @RequestHeader(value = "If-Match", required = false) String ifMatch) {
        VersionedDTO<AssetDTO> updated = assetUpdateService.applyUpdate(dto, uuid, ifMatch);
        return ResponseEntity.ok().eTag("\"" + updated.getVersion() + "\"").body(updated.getDto());
    }
}
