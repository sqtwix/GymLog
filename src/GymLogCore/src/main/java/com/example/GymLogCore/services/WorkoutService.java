package com.example.GymLogCore.services;

import com.example.GymLogCore.domain.Location;
import com.example.GymLogCore.domain.Type;
import com.example.GymLogCore.domain.User;
import com.example.GymLogCore.domain.Workout;
import com.example.GymLogCore.dto.CreateWorkoutRequest;
import com.example.GymLogCore.dto.UpdateWorkoutRequest;
import com.example.GymLogCore.dto.WorkoutResponse;
import com.example.GymLogCore.repository.LocationRepository;
import com.example.GymLogCore.repository.TypeRepository;
import com.example.GymLogCore.repository.UserRepository;
import com.example.GymLogCore.repository.WorkoutRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

@Service
@RequiredArgsConstructor
public class WorkoutService {
    private final WorkoutRepository workoutRepository;
    private final UserRepository userRepository;
    private final LocationRepository locationRepository;
    private final TypeRepository typeRepository;


    @Transactional(readOnly = true)
    public List<WorkoutResponse> getAllWorkouts(long userId) {
        return workoutRepository.findAllByUserId(userId).stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public WorkoutResponse getWorkout(long userId, long workoutId) {
        Workout workout = workoutRepository.findByIdAndUserId(workoutId, userId)
                .orElseThrow(() -> new RuntimeException("Workout not found"));

        return mapToResponse(workout);
    }

    @Transactional
    public Long createWorkout(CreateWorkoutRequest request, long userId) {
        validateWorkoutType(request.type_id());
        validateDuration(request.durationInMinutes());

        Workout workout = new Workout();
        Type type = typeRepository.findById(request.type_id())
                .orElseThrow(() -> new RuntimeException("Type not found"));
        workout.setType(type);

        Location location = null;
        if (request.location_id() != null) {
            location = locationRepository.findById(request.location_id())
                    .orElseThrow(() -> new RuntimeException("Location not found"));
        }
        workout.setLocation(location);


        workout.setDescription(request.description());
        workout.setDate(request.date());
        workout.setDurationMinutes(request.durationInMinutes());

        int reminderHours = request.reminderHours() == null ? 2 : request.reminderHours();

        if (!isReminderHoursInRange(reminderHours)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Reminder hours must be between 0 and 168"
            );
        }

        workout.setReminderHours(reminderHours);

        User user = userRepository.findById(userId).orElseThrow(() ->
                new RuntimeException("User not found"));
        workout.setUser(user);

        workoutRepository.save(workout);
        return workout.getId();
    }

    @Transactional
    public Long updateWorkout(long workoutId, UpdateWorkoutRequest request, long userId) {
        validateWorkoutType(request.type_id());
        validateDuration(request.durationInMinutes());

        Workout existingWorkout = workoutRepository.findByIdAndUserId(workoutId, userId)
                .orElseThrow(() -> new RuntimeException("Workout not found"));

        Type type = typeRepository.findById(request.type_id())
                .orElseThrow(() -> new RuntimeException("Type not found"));
        existingWorkout.setType(type);

        Location location = null;
        if (request.location_id() != null) {
            location = locationRepository.findById(request.location_id())
                    .orElseThrow(() -> new RuntimeException("Location not found"));
        }
        existingWorkout.setLocation(location);

        int reminderHours = request.reminderHours() == null ? 2 : request.reminderHours();

        if (!isReminderHoursInRange(reminderHours)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Reminder hours must be between 0 and 168"
            );
        }
        existingWorkout.setReminderHours(reminderHours);

        existingWorkout.setDescription(request.description());
        existingWorkout.setDate(request.date());
        existingWorkout.setDurationMinutes(request.durationInMinutes());

        workoutRepository.save(existingWorkout);
        return existingWorkout.getId();
    }

    @Transactional
    public void deleteWorkout(long workoutId, long userId) {
        Workout workout = workoutRepository.findByIdAndUserId(workoutId, userId)
                .orElseThrow(() -> new RuntimeException("Workout not found"));

        workoutRepository.delete(workout);
    }

    @Transactional
    public WorkoutResponse completeWorkout(Long workoutId, Long userId) {
        Workout workout = workoutRepository.findByIdAndUserId(workoutId, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Workout not found"));

        LocalDate today = LocalDate.now(ZoneId.of("Europe/Moscow"));

        if (!workout.getDate().toLocalDate().equals(today)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only today's workout can be completed"
            );
        }

        workout.setCompleted(true);


        return mapToResponse(workout);
    }


    private WorkoutResponse mapToResponse(Workout w) {
        String locationName = (w.getLocation() != null) ? w.getLocation().getLocation() : null;

        return new WorkoutResponse(
                w.getId(),
                w.getType().getType(),
                w.getDescription(),
                locationName,
                w.getDate(),
                w.getDurationMinutes(),
                w.isCompleted(),
                w.getReminderHours()
        );
    }

    private void validateWorkoutType(Long typeId) {
        if (typeId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Workout type is required");
        }
    }

    private void validateDuration(int durationInMinutes) {
        if (durationInMinutes < 5 || durationInMinutes > 400) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Workout duration must be between 5 and 400 minutes"
            );
        }
    }

    private boolean isReminderHoursInRange(int hours) {
        if (hours >= 0 && hours <= 168) {
            return true;
        }

        return false;
    }
}

