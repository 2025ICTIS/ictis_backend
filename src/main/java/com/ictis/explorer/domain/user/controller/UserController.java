package com.ictis.explorer.domain.user.controller;

import com.ictis.explorer.domain.review.dto.MyReviewResponse;
import com.ictis.explorer.domain.user.dto.*;
import com.ictis.explorer.domain.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@Tag(name = "User & Auth", description = "회원가입, 로그인, 내 정보, 내 리뷰, 랭킹 API")
@RestController
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @Operation(summary = "회원가입", description = "신규 사용자를 생성하고 201 Created를 반환합니다.")
    @PostMapping(value = "/user/create", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<SignUpResponse> createUser(@Valid @RequestBody SignUpRequest request) {
        SignUpResponse response = userService.signUp(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "로그인", description = "아이디/비밀번호를 검증하고 JWT 토큰을 반환합니다.")
    @PostMapping(value = "/login", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(userService.login(request));
    }

    @Operation(summary = "내 정보 조회", description = "로그인한 사용자의 정보, 스탬프 수, 리뷰 수를 조회합니다.")
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping(value = "/user/show/information", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<UserInformationResponse> showMyInformation(Authentication authentication) {
        return ResponseEntity.ok(userService.getUserInformation(authentication.getName()));
    }

    @Operation(summary = "내가 작성한 리뷰 목록 조회", description = "로그인한 사용자가 작성한 리뷰 목록을 최신순으로 조회합니다.")
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping(value = "/user/show/myReview", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<MyReviewResponse> showMyReviews(Authentication authentication) {
        return ResponseEntity.ok(userService.getMyReviews(authentication.getName()));
    }

    @Operation(summary = "사용자 랭킹 조회", description = "최초 개척(선점) 매장 수와 리뷰 수 기준으로 사용자 랭킹을 조회합니다.")
    @GetMapping(value = "/user/show/ranking", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<UserRankingResponse> showUserRanking() {
        return ResponseEntity.ok(userService.getUserRanking());
    }
}
