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

    public List<AssetDTO> getAllAssets(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long assetTypeUuid,
            @RequestParam(required = false) Long locationUuid,
            @RequestParam(required = false) Long assigneeUuid,
            @RequestParam(required = false) AssetStatus status,
            @RequestParam(required = false) Boolean isActive,
            @RequestParam(required = false) Boolean isOverdue,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String order,
            Pageable pageable) {
        if (sortBy != null) {
            String sortProperty = switch (sortBy) {
                case "typeId" -> "assetType.id";
                case "locationId" -> "location.id";
                case "assigneeId" -> "assignee.id";
                default -> sortBy;
            };

            org.springframework.data.domain.Sort.Direction direction = "desc".equalsIgnoreCase(order)
                    ? org.springframework.data.domain.Sort.Direction.DESC
                    : org.springframework.data.domain.Sort.Direction.ASC;
            pageable = org.springframework.data.domain.PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
                    org.springframework.data.domain.Sort.by(direction, sortProperty));
        }

        var spec = AssetSpecification.withFilter(search, assetTypeUuid, locationUuid, assigneeUuid, status, isActive,
                isOverdue);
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

    @GetMapping("/{uuid}")
    public ResponseEntity<AssetDTO> getAssetById(@PathVariable Long uuid) {
        VersionedDTO<AssetDTO> v = assetService.findByUuid(uuid);
        return ResponseEntity.ok().eTag("\"" + v.getVersion() + "\"").body(v.getDto());
    }

    @DeleteMapping("/{uuid}")
    public ResponseEntity<Void> deleteAsset(@PathVariable Long uuid) {
        assetService.deleteByUuid(uuid);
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
