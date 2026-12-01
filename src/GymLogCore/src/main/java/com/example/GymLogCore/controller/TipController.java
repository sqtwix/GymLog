package com.example.GymLogCore.controller;

import com.example.GymLogCore.dto.TipResponse;
import com.example.GymLogCore.services.TipService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@RestController
@RequestMapping("/api/tips")
@RequiredArgsConstructor
public class TipController {
    private final TipService tipService;

    @GetMapping
    public ResponseEntity<List<TipResponse>> getAllTips(
            @RequestParam(defaultValue = "en") String lang
    ) {
        List<TipResponse> response = tipService.getAllTips(lang);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/random")
    public ResponseEntity<TipResponse> getRandomTip(
            @RequestParam(defaultValue = "en") String lang
    ) {
        return ResponseEntity.ok(tipService.getRandomTip(lang));
    }
}
