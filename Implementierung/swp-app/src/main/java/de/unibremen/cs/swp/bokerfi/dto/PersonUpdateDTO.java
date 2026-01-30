package de.unibremen.cs.swp.bokerfi.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record PersonUpdateDTO(

                @Size(min = 2, max = 50) String firstName,

                @Size(min = 2, max = 50) String lastName,
                @Email String email,
                String password) {
}