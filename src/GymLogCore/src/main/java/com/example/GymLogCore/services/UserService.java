package com.example.GymLogCore.services;

import com.example.GymLogCore.domain.User;
import com.example.GymLogCore.dto.UpdateProfileRequest;
import com.example.GymLogCore.dto.UserProfileResponse;
import com.example.GymLogCore.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;

    @Transactional
    public UserProfileResponse updateUserInfo(
            User currentUser,
            UpdateProfileRequest request
    ) {
        User user = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        user.setUsername(request.username().trim());
        user.setBirthDate(request.birthDate());
        user.setGender(request.gender());

        return new UserProfileResponse(
                user.getId(),
                user.getDisplayName(),
                user.getEmail(),
                user.getBirthDate(),
                user.getGender()
        );
    }
}
