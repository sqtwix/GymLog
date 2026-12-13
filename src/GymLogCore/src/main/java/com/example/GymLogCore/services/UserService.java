package com.example.GymLogCore.services;

import com.example.GymLogCore.domain.User;
import com.example.GymLogCore.dto.UpdateProfileRequest;
import com.example.GymLogCore.dto.UserProfileResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {
    @Transactional
    public UserProfileResponse updateUserInfo(
            User currentUser,
            UpdateProfileRequest request
    ) {
        currentUser.setUsername(request.username());
        currentUser.setBirthDate(request.birthDate());
        currentUser.setGender(request.gender());

        return new UserProfileResponse(
                currentUser.getId(),
                currentUser.getDisplayName(),
                currentUser.getEmail(),
                currentUser.getBirthDate(),
                currentUser.getGender()
        );
    }
}
