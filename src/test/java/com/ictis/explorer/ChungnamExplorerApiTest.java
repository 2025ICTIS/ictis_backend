package com.ictis.explorer;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ChungnamExplorerApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("회원가입(201) -> 로그인(200) -> 내 정보/내 리뷰/리뷰작성/방문스탬프 전체 계약 검증")
    void fullUserAndStoreContractFlow() throws Exception {
        // 1. 회원가입 (201 Created)
        String signUpJson = """
                {
                  "username": "new_explorer",
                  "nickname": "신규탐험가",
                  "password": "password123"
                }
                """;
        mockMvc.perform(post("/user/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(signUpJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("new_explorer"));

        // 중복 회원가입 (409 Conflict)
        mockMvc.perform(post("/user/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(signUpJson))
                .andExpect(status().isConflict());

        // 2. 로그인 (200 OK & token 필드)
        String loginJson = """
                {
                  "username": "new_explorer",
                  "password": "password123"
                }
                """;
        MvcResult loginResult = mockMvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn();

        JsonNode loginNode = objectMapper.readTree(loginResult.getResponse().getContentAsString());
        String token = loginNode.get("token").asText();

        // 3. 인증 없이 내 정보 조회 시 401
        mockMvc.perform(get("/user/show/information"))
                .andExpect(status().isUnauthorized());

        // 4. 내 정보 조회 (계약 필드명 검증)
        mockMvc.perform(get("/user/show/information")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("new_explorer"))
                .andExpect(jsonPath("$.nickname").value("신규탐험가"))
                .andExpect(jsonPath("$.consumerType").isNotEmpty())
                .andExpect(jsonPath("$.stamps").value(0))
                .andExpect(jsonPath("$.reviews").value(0));

        // 5. 주소 기반 매장 검색 (longtitude, storeList, board, favorite 검증)
        MvcResult storeListResult = mockMvc.perform(get("/store/list")
                        .param("addressPart", "천안시 동남구"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.storeList", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$.storeList[0].latitude").isNumber())
                .andExpect(jsonPath("$.storeList[0].longtitude").isNumber())
                .andExpect(jsonPath("$.storeList[0].board").isArray())
                .andExpect(jsonPath("$.storeList[0].favorite").isArray())
                .andReturn();

        Long firstStoreId = objectMapper.readTree(storeListResult.getResponse().getContentAsString())
                .get("storeList").get(0).get("id").asLong();

        // 6. 리뷰 작성 확장 API (201 Created)
        mockMvc.perform(post("/store/{storeId}/review", firstStoreId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "content": "테스트 리뷰입니다." }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.postedTime").isNotEmpty())
                .andExpect(jsonPath("$.content").value("테스트 리뷰입니다."));

        // 7. 방문 스탬프 적립 확장 API (201 Created)
        mockMvc.perform(post("/store/{storeId}/visit", firstStoreId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.storeId").value(firstStoreId))
                .andExpect(jsonPath("$.totalStamps").value(1));

        // 8. 내가 작성한 리뷰 목록 조회
        mockMvc.perform(get("/user/show/myReview")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.board", hasSize(1)))
                .andExpect(jsonPath("$.board[0].content").value("테스트 리뷰입니다."));
    }

    @Test
    @DisplayName("랭킹 조회 및 AI 추천 Fallback 계약 검증")
    void rankingAndGptRecommendationContract() throws Exception {
        // 사용자 랭킹 조회
        mockMvc.perform(get("/user/show/ranking"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.users", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$.users[0].nickname").isNotEmpty())
                .andExpect(jsonPath("$.users[0].amountOfFirst").isNumber())
                .andExpect(jsonPath("$.users[0].amountOfReview").isNumber());

        // AI 맞춤 상권/가게 추천 (배열 직접 반환 + longtitude 키 검증)
        mockMvc.perform(post("/gpt/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "gender": "남자",
                                  "age": "20대",
                                  "address": "천안시 동남구"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$[0].name").isNotEmpty())
                .andExpect(jsonPath("$[0].address").isNotEmpty())
                .andExpect(jsonPath("$[0].hours").isNotEmpty())
                .andExpect(jsonPath("$[0].description").isNotEmpty())
                .andExpect(jsonPath("$[0].latitude").isNumber())
                .andExpect(jsonPath("$[0].longtitude").isNumber());
    }
}
