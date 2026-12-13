package com.example.GymLogCore.controller;

import com.example.GymLogCore.domain.User;
import com.example.GymLogCore.dto.TipResponse;
import com.example.GymLogCore.services.TipService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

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
            @AuthenticationPrincipal User user,
            @RequestParam(name = "lang", defaultValue = "en") String language
    ) {
        return ResponseEntity.ok(tipService.getRandomTip(user.getId(), language));
    }
}
