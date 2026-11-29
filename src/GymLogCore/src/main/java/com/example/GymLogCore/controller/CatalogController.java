package com.example.GymLogCore.controller;

import com.example.GymLogCore.dto.WorkoutLocationOption;
import com.example.GymLogCore.dto.WorkoutTypeOption;
import com.example.GymLogCore.repository.LocationRepository;
import com.example.GymLogCore.repository.TypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/catalog")
@RequiredArgsConstructor
public class CatalogController {
    private final TypeRepository typeRepository;
    private final LocationRepository locationRepository;

    @GetMapping("/types")
    public ResponseEntity<List<WorkoutTypeOption>> getWorkoutTypes() {
        List<WorkoutTypeOption> types = typeRepository.findAll(Sort.by(Sort.Direction.ASC, "id"))
                .stream()
                .map(type -> new WorkoutTypeOption(type.getId(), type.getType()))
                .toList();
        return ResponseEntity.ok(types);
    }

    @GetMapping("/locations")
    public ResponseEntity<List<WorkoutLocationOption>> getWorkoutLocations() {
        List<WorkoutLocationOption> locations = locationRepository.findAll(Sort.by(Sort.Direction.ASC, "id"))
                .stream()
                .map(location -> new WorkoutLocationOption(location.getId(), location.getLocation()))
                .toList();
        return ResponseEntity.ok(locations);
    }
}
