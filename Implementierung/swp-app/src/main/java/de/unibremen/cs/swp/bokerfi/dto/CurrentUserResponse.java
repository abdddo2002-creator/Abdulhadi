package de.unibremen.cs.swp.bokerfi.dto;

import java.util.List;

public record CurrentUserResponse(
        Long uuid,
        String email,
        List<String> userRoles
) {}
