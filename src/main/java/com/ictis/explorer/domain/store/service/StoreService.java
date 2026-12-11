package com.ictis.explorer.domain.store.service;

import com.ictis.explorer.domain.review.dto.ReviewBoardItem;
import com.ictis.explorer.domain.review.dto.ReviewCreateRequest;
import com.ictis.explorer.domain.review.entity.Review;
import com.ictis.explorer.domain.review.repository.ReviewRepository;
import com.ictis.explorer.domain.store.dto.StoreListResponse;
import com.ictis.explorer.domain.store.dto.StoreVisitResponse;
import com.ictis.explorer.domain.store.entity.Store;
import com.ictis.explorer.domain.store.entity.StoreVisit;
import com.ictis.explorer.domain.store.repository.StoreRepository;
import com.ictis.explorer.domain.store.repository.StoreVisitRepository;
import com.ictis.explorer.domain.user.entity.User;
import com.ictis.explorer.domain.user.service.UserService;
import com.ictis.explorer.global.error.ApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StoreService {

    private final StoreRepository storeRepository;
    private final ReviewRepository reviewRepository;
    private final StoreVisitRepository storeVisitRepository;
    private final UserService userService;

    public StoreListResponse searchStores(String addressPart) {
        List<Store> stores;
        if (addressPart == null || addressPart.isBlank()) {
            stores = storeRepository.findAll();
        } else {
            String trimmed = addressPart.trim();
            stores = storeRepository.findByAddressContainingIgnoreCase(trimmed);
            if (stores.isEmpty() && trimmed.contains(" ")) {
                List<String> tokens = Arrays.stream(trimmed.split("\\s+"))
                        .filter(token -> !token.isBlank())
                        .toList();
                stores = storeRepository.findAll().stream()
                        .filter(store -> tokens.stream()
                                .allMatch(token -> store.getAddress().toLowerCase().contains(token.toLowerCase())))
                        .toList();
            }
        }

        List<StoreListResponse.StoreItem> items = stores.stream()
                .map(StoreListResponse.StoreItem::from)
                .toList();

        return new StoreListResponse(items);
    }

    @Transactional
    public ReviewBoardItem createReview(Long storeId, String username, ReviewCreateRequest request) {
        User user = userService.findByUsernameOrThrow(username);
        Store store = storeRepository.findById(storeId)
                .orElseThrow(() -> ApiException.notFound("매장을 찾을 수 없습니다. (storeId=" + storeId + ")"));

        Review review = Review.builder()
                .user(user)
                .store(store)
                .content(request.content().trim())
                .build();

        Review saved = reviewRepository.save(review);

        long stamps = storeVisitRepository.countByUserId(user.getId());
        long reviews = reviewRepository.countByUserId(user.getId());
        user.refreshConsumerType(stamps, reviews);

        return ReviewBoardItem.from(saved);
    }

    @Transactional
    public StoreVisitResponse recordVisit(Long storeId, String username) {
        User user = userService.findByUsernameOrThrow(username);
        Store store = storeRepository.findById(storeId)
                .orElseThrow(() -> ApiException.notFound("매장을 찾을 수 없습니다. (storeId=" + storeId + ")"));

        if (storeVisitRepository.existsByUserIdAndStoreId(user.getId(), store.getId())) {
            throw ApiException.conflict("이미 방문 스탬프를 적립한 매장입니다.");
        }

        StoreVisit visit = StoreVisit.builder()
                .user(user)
                .store(store)
                .build();
        StoreVisit savedVisit = storeVisitRepository.save(visit);

        boolean firstVisitor = store.assignFirstUserIfAbsent(user.getId());

        long stamps = storeVisitRepository.countByUserId(user.getId());
        long reviews = reviewRepository.countByUserId(user.getId());
        user.refreshConsumerType(stamps, reviews);

        return new StoreVisitResponse(
                store.getId(),
                store.getName(),
                firstVisitor,
                store.getFirstUserId(),
                stamps,
                savedVisit.getVisitedAt()
        );
    }
}
