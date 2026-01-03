package de.unibremen.cs.swp.bokerfi.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record ReservationCreateDTO(
        @NotNull
        @JsonFormat(pattern = "dd.MM.yyyy HH:mm") // Das gewünschte deutsche Format
        LocalDateTime start,

        @NotNull
        @JsonFormat(pattern = "dd.MM.yyyy HH:mm")
        LocalDateTime end,

        @NotNull
        Long personUuid,

        @NotNull
        Long facilityUuid
) {}