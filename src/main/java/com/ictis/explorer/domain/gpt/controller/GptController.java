package com.ictis.explorer.domain.gpt.controller;

import com.ictis.explorer.domain.gpt.dto.GptChatRequest;
import com.ictis.explorer.domain.gpt.dto.GptRecommendationItem;
import com.ictis.explorer.domain.gpt.service.GptRecommendationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "AI Recommendation", description = "AI 맞춤 상권/가게 추천 API")
@RestController
@RequiredArgsConstructor
public class GptController {

    private final GptRecommendationService gptRecommendationService;

    @Operation(
            summary = "AI 맞춤 상권/가게 추천",
            description = "성별, 연령대, 지역을 기반으로 충남 로컬 가게를 추천합니다. OpenAI API 키가 없으면 DB/Mock Fallback으로 자동 동작합니다."
    )
    @PostMapping(value = "/gpt/chat", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<GptRecommendationItem>> recommendStores(@Valid @RequestBody GptChatRequest request) {
        return ResponseEntity.ok(gptRecommendationService.recommendStores(request));
    }
}
