package com.example.GymLogCore.dto;

import java.time.LocalDateTime;

public record WorkoutResponse(
        Long id,
        String type,
        String description,
        String location,
        LocalDateTime date,
        int durationInMinutes,
        boolean completed,
        Integer reminderHours
) {
}
