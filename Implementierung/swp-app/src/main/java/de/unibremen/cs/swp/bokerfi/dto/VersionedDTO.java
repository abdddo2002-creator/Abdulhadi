package de.unibremen.cs.swp.bokerfi.dto;
@Getter
public class VersionedDTO<D> {

    private final D dto;

    private final Long version;

    public VersionedDTO(D pDto, Long pVersion) {
        dto = pDto;
        version = pVersion;
    }
}