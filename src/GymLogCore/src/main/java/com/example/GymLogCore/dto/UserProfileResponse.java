package com.example.GymLogCore.dto;

import com.example.GymLogCore.domain.Gender;
import java.time.LocalDateTime;

public record UserProfileResponse(
        Long id,
        String username,
        String email,
        LocalDateTime birthDate,
        Gender gender
) {
}
