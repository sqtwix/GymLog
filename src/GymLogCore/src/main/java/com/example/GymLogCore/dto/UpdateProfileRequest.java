package com.example.GymLogCore.dto;

import com.example.GymLogCore.domain.Gender;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record UpdateProfileRequest(
        @NotBlank
        @Size(max = 255)
        String username,

        @NotNull
        @Past
        LocalDateTime birthDate,

        @NotNull
        Gender gender
) {
}
