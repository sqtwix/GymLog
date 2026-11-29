package com.example.GymLogCore.dto;

public record AuthResponse(
        String token,
        UserInfo user
) {
    public record UserInfo(Long id, String username, String email) {}
}
