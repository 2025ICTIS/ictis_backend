package com.ictis.explorer.domain.store.controller;

import com.ictis.explorer.domain.review.dto.ReviewBoardItem;
import com.ictis.explorer.domain.review.dto.ReviewCreateRequest;
import com.ictis.explorer.domain.store.dto.StoreListResponse;
import com.ictis.explorer.domain.store.dto.StoreVisitResponse;
import com.ictis.explorer.domain.store.service.StoreService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Store & Stamp", description = "주소 기반 매장 검색, 리뷰 작성, 방문 스탬프 적립 API")
@RestController
@RequestMapping("/store")
@RequiredArgsConstructor
public class StoreController {

    private final StoreService storeService;

    @Operation(summary = "주소 기반 매장 검색", description = "addressPart에 해당하는 충남 지역 매장 목록과 리뷰/즐겨찾기를 조회합니다.")
    @GetMapping(value = "/list", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<StoreListResponse> listStores(
            @Parameter(description = "검색할 주소 키워드 (미입력 시 전체 조회)", example = "천안시 동남구")
            @RequestParam(name = "addressPart", required = false) String addressPart
    ) {
        return ResponseEntity.ok(storeService.searchStores(addressPart));
    }

    @Operation(summary = "매장 리뷰 작성 (확장 API)", description = "특정 매장에 리뷰를 등록하고 201 Created를 반환합니다.")
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping(value = "/{storeId}/review", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ReviewBoardItem> createReview(
            @PathVariable Long storeId,
            @Valid @RequestBody ReviewCreateRequest request,
            Authentication authentication
    ) {
        ReviewBoardItem response = storeService.createReview(storeId, authentication.getName(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "방문 스탬프 적립 (확장 API)", description = "매장 방문 스탬프를 적립합니다. 최초 방문자인 경우 해당 매장의 firstUserId로 등록됩니다.")
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping(value = "/{storeId}/visit", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<StoreVisitResponse> visitStore(
            @PathVariable Long storeId,
            Authentication authentication
    ) {
        StoreVisitResponse response = storeService.recordVisit(storeId, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
