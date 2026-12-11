package com.ictis.explorer.domain.user.service;

import com.ictis.explorer.domain.review.dto.MyReviewResponse;
import com.ictis.explorer.domain.review.dto.ReviewBoardItem;
import com.ictis.explorer.domain.review.repository.ReviewRepository;
import com.ictis.explorer.domain.store.repository.StoreRepository;
import com.ictis.explorer.domain.store.repository.StoreVisitRepository;
import com.ictis.explorer.domain.user.dto.*;
import com.ictis.explorer.domain.user.entity.User;
import com.ictis.explorer.domain.user.repository.UserRepository;
import com.ictis.explorer.global.error.ApiException;
import com.ictis.explorer.global.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final ReviewRepository reviewRepository;
    private final StoreRepository storeRepository;
    private final StoreVisitRepository storeVisitRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    @Transactional
    public SignUpResponse signUp(SignUpRequest request) {
        String normalizedUsername = request.username().trim();
        if (userRepository.existsByUsername(normalizedUsername)) {
            throw ApiException.conflict("이미 사용 중인 아이디입니다: " + normalizedUsername);
        }

        User user = User.builder()
                .username(normalizedUsername)
                .nickname(request.nickname().trim())
                .password(passwordEncoder.encode(request.password()))
                .consumerType("초보 탐험가")
                .build();

        User saved = userRepository.save(user);
        return new SignUpResponse(
                saved.getId(),
                saved.getUsername(),
                saved.getNickname(),
                "회원가입이 완료되었습니다."
        );
    }

    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.username().trim())
                .orElseThrow(() -> ApiException.unauthorized("아이디 또는 비밀번호가 올바르지 않습니다."));

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw ApiException.unauthorized("아이디 또는 비밀번호가 올바르지 않습니다.");
        }

        String token = jwtTokenProvider.createToken(user.getId(), user.getUsername());
        return new LoginResponse(token);
    }

    public UserInformationResponse getUserInformation(String username) {
        User user = findByUsernameOrThrow(username);
        long stamps = storeVisitRepository.countByUserId(user.getId());
        long reviews = reviewRepository.countByUserId(user.getId());

        return new UserInformationResponse(
                user.getUsername(),
                user.getNickname(),
                user.getConsumerType(),
                stamps,
                reviews
        );
    }

    public MyReviewResponse getMyReviews(String username) {
        User user = findByUsernameOrThrow(username);
        List<ReviewBoardItem> items = reviewRepository.findByUserIdOrderByPostedTimeDesc(user.getId())
                .stream()
                .map(ReviewBoardItem::from)
                .toList();

        return new MyReviewResponse(items);
    }

    public UserRankingResponse getUserRanking() {
        List<User> allUsers = userRepository.findAll();

        Map<Long, Long> firstCountMap = new HashMap<>();
        for (Object[] row : storeRepository.countFirstStoresByUserId()) {
            firstCountMap.put((Long) row[0], (Long) row[1]);
        }

        Map<Long, Long> reviewCountMap = new HashMap<>();
        for (Object[] row : reviewRepository.countReviewsByUserId()) {
            reviewCountMap.put((Long) row[0], (Long) row[1]);
        }

        List<UserRankingResponse.UserRankingItem> rankings = allUsers.stream()
                .map(u -> new UserRankingResponse.UserRankingItem(
                        u.getNickname(),
                        firstCountMap.getOrDefault(u.getId(), 0L),
                        reviewCountMap.getOrDefault(u.getId(), 0L)
                ))
                .sorted(Comparator
                        .comparingLong(UserRankingResponse.UserRankingItem::amountOfFirst).reversed()
                        .thenComparing(Comparator.comparingLong(UserRankingResponse.UserRankingItem::amountOfReview).reversed())
                        .thenComparing(UserRankingResponse.UserRankingItem::nickname))
                .toList();

        return new UserRankingResponse(rankings);
    }

    public User findByUsernameOrThrow(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> ApiException.unauthorized("인증된 사용자 정보를 찾을 수 없습니다."));
    }
}
