package de.unibremen.cs.swp.bokerfi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PersonUpdateDTO(

        @NotBlank
        @Size(min= 2,max = 50)
        String firstName,

        @NotBlank
        @Size(min= 2,max = 50)
        String lastName,
        String password
) {}