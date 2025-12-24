package de.unibremen.cs.swp.bokerfi.dto;

/**
 * DTO für das Anlegen einer neuen Person.
 * Enthält nur die notwendigen Nutzdaten.
 */
public record PersonCreateDTO(String firstName, String lastName, String email) {}