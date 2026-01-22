package de.unibremen.cs.swp.bokerfi.dto;

import de.unibremen.cs.swp.bokerfi.model.UserRole;

public record PersonDTO(String firstName, String lastName, String email, long uuid, UserRole role) {}
