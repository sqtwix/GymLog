package com.example.GymLogCore.services;

import com.example.GymLogCore.domain.Tip;
import com.example.GymLogCore.dto.TipResponse;
import com.example.GymLogCore.repository.TipRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TipService {
    private final TipRepository tipRepository;

    @Transactional(readOnly = true)
    public List<TipResponse> getAllTips(String language) {
        return tipRepository.findAll()
                .stream()
                .map(tip -> toResponse(tip, language))
                .toList();
    }

    @Transactional(readOnly = true)
    public TipResponse getRandomTip(Long userId, String language) {
        Tip tip = tipRepository.findRandomTipForUser(userId)
                .orElseThrow(() -> new RuntimeException("No tips found"));
        return toResponse(tip, language);
    }

    private TipResponse toResponse(Tip tip, String language) {
        String text = language != null && language.toLowerCase().startsWith("ru")
                ? tip.getTipRu()
                : tip.getTipEn();
        return new TipResponse(tip.getId(), text);
    }
}
