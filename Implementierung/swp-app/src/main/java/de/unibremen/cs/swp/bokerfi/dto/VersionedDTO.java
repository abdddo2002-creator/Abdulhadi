package de.unibremen.cs.swp.bokerfi.dto;

import lombok.Getter;

@Getter
public class VersionedDTO<D> {

    private final D dto;
    private final Long version;

    public VersionedDTO(D pDto, Long pVersion) {  // ✓ Richtig: D, nicht DTO
        dto = pDto;
        version = pVersion;
    }
}