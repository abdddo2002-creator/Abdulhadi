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

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/v1/assets")
public class AssetController {

    private static final Logger log = LoggerFactory.getLogger(AssetController.class);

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
            @RequestParam(required = false) String sortDirection,
            @RequestParam(required = false) String sortOrder,
            Pageable pageable) {

        // ... sorting logic ...
        // Replicating existing logic abbreviated for patch
        log.info("DEBUG: sortBy={}, order={}, sortDirection={}, sortOrder={}", sortBy, order, sortDirection, sortOrder);

        // Fallback checks...
        if (order == null) {
            if (sortDirection != null)
                order = sortDirection;
            else if (sortOrder != null)
                order = sortOrder;
        }

        org.springframework.data.domain.Sort effectiveSort = org.springframework.data.domain.Sort.unsorted();

        if (sortBy != null) {
            String sortProperty = switch (sortBy) {
                case "typeId" -> "assetType.id";
                case "locationId" -> "location.id";
                case "assigneeId" -> "assignee.id";
                default -> sortBy;
            };

            org.springframework.data.domain.Sort.Direction direction;
            if (order != null) {
                direction = "desc".equalsIgnoreCase(order) ? org.springframework.data.domain.Sort.Direction.DESC
                        : org.springframework.data.domain.Sort.Direction.ASC;
            } else if (pageable.getSort().getOrderFor(sortBy) != null) {
                direction = pageable.getSort().getOrderFor(sortBy).getDirection();
            } else {
                direction = org.springframework.data.domain.Sort.Direction.ASC;
            }
            effectiveSort = org.springframework.data.domain.Sort.by(direction, sortProperty);

        } else if (pageable.getSort().isSorted()) {
            java.util.List<org.springframework.data.domain.Sort.Order> newOrders = pageable.getSort().stream()
                    .map(o -> {
                        String prop = o.getProperty();
                        String mappedProp = switch (prop) {
                            case "typeId" -> "assetType.id";
                            case "locationId" -> "location.id";
                            case "assigneeId" -> "assignee.id";
                            default -> prop;
                        };
                        return new org.springframework.data.domain.Sort.Order(o.getDirection(), mappedProp);
                    })
                    .collect(java.util.stream.Collectors.toList());
            effectiveSort = org.springframework.data.domain.Sort.by(newOrders);
        } else {
            org.springframework.data.domain.Sort.Direction direction = org.springframework.data.domain.Sort.Direction.ASC;
            if (order != null) {
                direction = "desc".equalsIgnoreCase(order) ? org.springframework.data.domain.Sort.Direction.DESC
                        : org.springframework.data.domain.Sort.Direction.ASC;
            }
            effectiveSort = org.springframework.data.domain.Sort.by(direction, "id");
        }

        if (effectiveSort.getOrderFor("id") == null) {
            effectiveSort = effectiveSort.and(
                    org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.ASC, "id"));
        }

        pageable = org.springframework.data.domain.PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
                effectiveSort);

        var spec = AssetSpecification.withFilter(search, assetTypeUuid, locationUuid, assigneeUuid, status, isActive,
                isOverdue);
        return assetService.findAll(spec, pageable);
    }

    @PostMapping
    public ResponseEntity<AssetDTO> createAsset(@RequestBody AssetCreateDTO dto) {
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

    @PostMapping("/{uuid}/assign")
    public ResponseEntity<AssetDTO> assignAsset(@PathVariable Long uuid, @RequestBody AssetUpdateDTO dto) {
        if (dto.assigneeUuid() == null) {
            throw new de.unibremen.cs.swp.bokerfi.service.exception.BokerfiException(
                    de.unibremen.cs.swp.bokerfi.service.error.BokerfiErrorCode.VALIDATION_ERROR);
        }
        VersionedDTO<AssetDTO> assigned = assetService.assign(uuid, dto.assigneeUuid());
        return ResponseEntity.ok().eTag("\"" + assigned.getVersion() + "\"").body(assigned.getDto());
    }

    @PostMapping("/{uuid}/confirm-handover")
    public ResponseEntity<AssetDTO> confirmHandover(@PathVariable Long uuid) {
        VersionedDTO<AssetDTO> result = assetService.confirmHandover(uuid);
        return ResponseEntity.ok().eTag("\"" + result.getVersion() + "\"").body(result.getDto());
    }

    @PostMapping("/{uuid}/mark-lost")
    public ResponseEntity<AssetDTO> markAsLost(@PathVariable Long uuid) {
        VersionedDTO<AssetDTO> result = assetService.markAsLost(uuid);
        return ResponseEntity.ok().eTag("\"" + result.getVersion() + "\"").body(result.getDto());
    }

    // NEW ENDPOINTS
    @PostMapping("/{uuid}/mark-for-repair-return")
    public ResponseEntity<AssetDTO> markForRepairReturn(@PathVariable Long uuid) {
        VersionedDTO<AssetDTO> result = assetService.markForRepairReturn(uuid);
        return ResponseEntity.ok().eTag("\"" + result.getVersion() + "\"").body(result.getDto());
    }

    @PostMapping("/{uuid}/confirm-repair-return")
    public ResponseEntity<AssetDTO> confirmRepairReturn(@PathVariable Long uuid) {
        VersionedDTO<AssetDTO> result = assetService.confirmRepairReturn(uuid);
        return ResponseEntity.ok().eTag("\"" + result.getVersion() + "\"").body(result.getDto());
    }

    @PostMapping("/{uuid}/mark-for-final-return")
    public ResponseEntity<AssetDTO> markForFinalReturn(@PathVariable Long uuid) {
        VersionedDTO<AssetDTO> result = assetService.markForFinalReturn(uuid);
        return ResponseEntity.ok().eTag("\"" + result.getVersion() + "\"").body(result.getDto());
    }

    @PostMapping("/{uuid}/confirm-final-return")
    public ResponseEntity<AssetDTO> confirmFinalReturn(@PathVariable Long uuid) {
        VersionedDTO<AssetDTO> result = assetService.confirmFinalReturn(uuid);
        return ResponseEntity.ok().eTag("\"" + result.getVersion() + "\"").body(result.getDto());
    }
}
