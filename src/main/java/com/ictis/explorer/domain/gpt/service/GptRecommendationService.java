package com.ictis.explorer.domain.gpt.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ictis.explorer.domain.gpt.dto.GptChatRequest;
import com.ictis.explorer.domain.gpt.dto.GptRecommendationItem;
import com.ictis.explorer.domain.store.entity.Store;
import com.ictis.explorer.domain.store.repository.StoreRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;

import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GptRecommendationService {

    private static final int RECOMMENDATION_LIMIT = 4;

    private final StoreRepository storeRepository;
    private final ObjectMapper objectMapper;

    @Value("${app.openai.api-key:}")
    private String openAiApiKey;

    @Value("${app.openai.base-url:https://api.openai.com/v1}")
    private String openAiBaseUrl;

    @Value("${app.openai.model:gpt-4o-mini}")
    private String openAiModel;

    public List<GptRecommendationItem> recommendStores(GptChatRequest request) {
        if (StringUtils.hasText(openAiApiKey)) {
            try {
                List<GptRecommendationItem> aiResults = callOpenAi(request);
                if (!aiResults.isEmpty()) {
                    return aiResults;
                }
            } catch (Exception ex) {
                log.warn("OpenAI recommendation failed, falling back to DB/Mock recommender: {}", ex.getMessage());
            }
        }
        return recommendFromDatabaseOrMock(request);
    }

    private List<GptRecommendationItem> callOpenAi(GptChatRequest request) throws Exception {
        RestClient restClient = RestClient.builder()
                .baseUrl(openAiBaseUrl)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + openAiApiKey.trim())
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();

        String systemPrompt = """
                당신은 충청남도 숨은 맛집과 로컬 상권을 추천하는 여행 큐레이터입니다.
                반드시 아래 JSON 배열 형식으로만 응답하고, 다른 설명이나 마크다운 코드블록은 포함하지 마세요.
                경도 필드명은 반드시 "longtitude"로 작성하세요.
                [
                  {
                    "name": "가게 이름",
                    "address": "충청남도 ...",
                    "hours": "매일 10:00 - 21:00",
                    "description": "가게 한 줄 소개",
                    "latitude": 36.8151,
                    "longtitude": 127.1139
                  }
                ]
                """;

        String userPrompt = String.format(
                "성별: %s, 연령대: %s, 희망 지역: %s. 이 조건에 어울리는 충청남도 로컬 맛집 또는 상권 가게 4곳을 추천해 주세요.",
                request.gender(), request.age(), request.address()
        );

        Map<String, Object> payload = Map.of(
                "model", openAiModel,
                "temperature", 0.7,
                "messages", List.of(
                        Map.of("role", "system", "content", systemPrompt),
                        Map.of("role", "user", "content", userPrompt)
                )
        );

        String responseBody = restClient.post()
                .uri("/chat/completions")
                .body(payload)
                .retrieve()
                .body(String.class);

        if (!StringUtils.hasText(responseBody)) {
            return List.of();
        }

        JsonNode root = objectMapper.readTree(responseBody);
        String content = root.path("choices").path(0).path("message").path("content").asText("");
        if (!StringUtils.hasText(content)) {
            return List.of();
        }

        String cleanedJson = stripCodeFence(content.trim());
        List<GptRecommendationItem> parsed = objectMapper.readValue(
                cleanedJson,
                new TypeReference<List<GptRecommendationItem>>() {}
        );
        return parsed.stream()
                .filter(item -> item.name() != null && item.latitude() != null && item.longtitude() != null)
                .toList();
    }

    private String stripCodeFence(String text) {
        String cleaned = text;
        if (cleaned.startsWith("```")) {
            int firstNewline = cleaned.indexOf('\n');
            if (firstNewline > 0) {
                cleaned = cleaned.substring(firstNewline + 1);
            }
            if (cleaned.endsWith("```")) {
                cleaned = cleaned.substring(0, cleaned.length() - 3);
            }
        }
        return cleaned.trim();
    }

    private List<GptRecommendationItem> recommendFromDatabaseOrMock(GptChatRequest request) {
        List<Store> allStores = storeRepository.findAll();
        if (allStores.isEmpty()) {
            return buildStaticMockRecommendations(request);
        }

        String address = request.address().trim();
        List<String> keywords = extractRegionKeywords(address);

        LinkedHashSet<Store> matched = new LinkedHashSet<>();
        for (String keyword : keywords) {
            for (Store store : allStores) {
                if (store.getAddress().contains(keyword)) {
                    matched.add(store);
                }
            }
        }

        List<Store> selected = new ArrayList<>(matched);
        if (selected.size() < RECOMMENDATION_LIMIT) {
            for (Store store : allStores) {
                if (!matched.contains(store)) {
                    selected.add(store);
                }
                if (selected.size() >= RECOMMENDATION_LIMIT) {
                    break;
                }
            }
        }

        String personaTag = String.format("[%s %s 추천] ", request.age().trim(), request.gender().trim());

        return selected.stream()
                .limit(RECOMMENDATION_LIMIT)
                .map(store -> GptRecommendationItem.from(store, personaTag + store.getDescription()))
                .toList();
    }

    private List<String> extractRegionKeywords(String address) {
        LinkedHashSet<String> keywords = new LinkedHashSet<>();
        keywords.add(address);

        String[] tokens = address.split("\\s+");
        for (String token : tokens) {
            if (token.isBlank()) {
                continue;
            }
            keywords.add(token);
            if (token.length() >= 3 && (token.endsWith("시") || token.endsWith("군") || token.endsWith("구"))) {
                keywords.add(token.substring(0, token.length() - 1));
            }
        }
        return new ArrayList<>(keywords);
    }

    private List<GptRecommendationItem> buildStaticMockRecommendations(GptChatRequest request) {
        String personaTag = String.format("[%s %s 추천] ", request.age().trim(), request.gender().trim());
        return List.of(
                new GptRecommendationItem(
                        "병천 청화집 순대",
                        "충청남도 천안시 동남구 병천면 아우내순대길 47",
                        "매일 09:00 - 20:00",
                        personaTag + "담백한 국물과 야채 순대로 유명한 병천 로컬 노포 맛집",
                        36.7591,
                        127.2984
                ),
                new GptRecommendationItem(
                        "공주 제민천 밤파이 하우스",
                        "충청남도 공주시 제민천1길 52",
                        "화-일 10:30 - 20:00",
                        personaTag + "공주 알밤을 듬뿍 넣은 수제 밤파이와 드립 커피 전문점",
                        36.4558,
                        127.1243
                ),
                new GptRecommendationItem(
                        "보령 대천항 해물칼국수",
                        "충청남도 보령시 대천항로 334",
                        "매일 10:00 - 21:00",
                        personaTag + "서해 바지락과 꽃게를 아낌없이 넣은 시원한 해물칼국수",
                        36.3274,
                        126.5061
                )
        );
    }
}
