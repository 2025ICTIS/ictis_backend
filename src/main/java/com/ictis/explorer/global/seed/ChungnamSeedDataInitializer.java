package com.ictis.explorer.global.seed;

import com.ictis.explorer.domain.review.entity.Review;
import com.ictis.explorer.domain.review.repository.ReviewRepository;
import com.ictis.explorer.domain.store.entity.Store;
import com.ictis.explorer.domain.store.entity.StoreVisit;
import com.ictis.explorer.domain.store.repository.StoreRepository;
import com.ictis.explorer.domain.store.repository.StoreVisitRepository;
import com.ictis.explorer.domain.user.entity.User;
import com.ictis.explorer.domain.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
public class ChungnamSeedDataInitializer implements ApplicationRunner {

    private final UserRepository userRepository;
    private final StoreRepository storeRepository;
    private final ReviewRepository reviewRepository;
    private final StoreVisitRepository storeVisitRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (storeRepository.count() > 0 || userRepository.count() > 0) {
            log.info("Seed data already exists. Skipping initialization.");
            return;
        }

        log.info("Initializing Chungnam Explorer seed data...");

        // 1. 샘플 사용자 생성 (비밀번호 공통: 1234)
        String encodedPw = passwordEncoder.encode("1234");
        User explorerA = userRepository.save(User.builder()
                .username("explorer1")
                .nickname("탐험가A")
                .password(encodedPw)
                .consumerType("충남 마스터")
                .build());

        User cheonanFoodie = userRepository.save(User.builder()
                .username("explorer2")
                .nickname("천안미식가")
                .password(encodedPw)
                .consumerType("미식가")
                .build());

        User gongjuWalker = userRepository.save(User.builder()
                .username("explorer3")
                .nickname("백제여행자")
                .password(encodedPw)
                .consumerType("충남 탐험가")
                .build());

        User westSeaLover = userRepository.save(User.builder()
                .username("explorer4")
                .nickname("서해바다러버")
                .password(encodedPw)
                .consumerType("초보 탐험가")
                .build());

        // 2. 충청남도 주요 시·군 샘플 매장 생성 (천안, 공주, 보령, 아산, 서산, 부여, 태안, 논산)
        Store s1 = storeRepository.save(Store.builder()
                .name("병천 청화집 순대")
                .address("충청남도 천안시 동남구 병천면 아우내순대길 47")
                .hours("매일 09:00 - 20:00")
                .description("진한 사골 육수와 담백한 병천 전통 야채순대로 사랑받는 천안 대표 노포")
                .latitude(36.7591)
                .longitude(127.2984)
                .firstUserId(explorerA.getId())
                .build());

        Store s2 = storeRepository.save(Store.builder()
                .name("뚜쥬루 빵돌가마마을")
                .address("충청남도 천안시 동남구 풍세로 706")
                .hours("매일 08:00 - 22:00")
                .description("천안 로컬 원재료와 돌가마로 구워내는 천안 명물 베이커리 테마 상권")
                .latitude(36.7745)
                .longitude(127.1528)
                .firstUserId(cheonanFoodie.getId())
                .build());

        Store s3 = storeRepository.save(Store.builder()
                .name("신부동 골목 로스터리")
                .address("충청남도 천안시 동남구 신부동 먹거리10길 18")
                .hours("매일 11:00 - 22:00")
                .description("직접 로스팅한 스페셜티 원두와 호두 디저트가 어우러진 감성 카페")
                .latitude(36.8194)
                .longitude(127.1563)
                .firstUserId(cheonanFoodie.getId())
                .build());

        Store s4 = storeRepository.save(Store.builder()
                .name("불당동 백년 국수집")
                .address("충청남도 천안시 서북구 불당21로 67")
                .hours("화-일 11:00 - 20:30")
                .description("멸치 다시마 육수에 직접 뽑은 생면으로 깊은 맛을 내는 로컬 국수 맛집")
                .latitude(36.8124)
                .longitude(127.1086)
                .firstUserId(explorerA.getId())
                .build());

        Store s5 = storeRepository.save(Store.builder()
                .name("제민천 밤파이 하우스")
                .address("충청남도 공주시 제민천1길 52")
                .hours("화-일 10:30 - 20:00")
                .description("공주 알밤을 통째로 넣은 바삭한 수제 밤파이와 드립 커피를 즐기는 공간")
                .latitude(36.4558)
                .longitude(127.1243)
                .firstUserId(gongjuWalker.getId())
                .build());

        Store s6 = storeRepository.save(Store.builder()
                .name("공산성 옛날 짬뽕")
                .address("충청남도 공주시 금성동 웅진로 210")
                .hours("수-월 10:30 - 19:30")
                .description("불향 가득한 고기 육수로 공주 현지인과 여행객 모두 줄 서는 중식 노포")
                .latitude(36.4623)
                .longitude(127.1257)
                .firstUserId(explorerA.getId())
                .build());

        Store s7 = storeRepository.save(Store.builder()
                .name("대천항 해물칼국수")
                .address("충청남도 보령시 대천항로 334")
                .hours("매일 10:00 - 21:00")
                .description("서해 바지락과 제철 꽃게를 듬뿍 넣어 끓여내는 시원한 보령 바다 칼국수")
                .latitude(36.3274)
                .longitude(126.5061)
                .firstUserId(westSeaLover.getId())
                .build());

        Store s8 = storeRepository.save(Store.builder()
                .name("무창포 노을 횟집")
                .address("충청남도 보령시 웅천읍 열린바다1길 42")
                .hours("매일 11:00 - 21:30")
                .description("서해 낙조를 바라보며 신선한 자연산 회와 매운탕을 맛볼 수 있는 로컬 식당")
                .latitude(36.2458)
                .longitude(126.5371)
                .firstUserId(null)
                .build());

        Store s9 = storeRepository.save(Store.builder()
                .name("온양온천 전통 어죽")
                .address("충청남도 아산시 온천대로 1472")
                .hours("매일 10:30 - 20:30")
                .description("온양온천역 인근에서 30년째 얼큰하고 구수한 충남식 어죽을 선보이는 맛집")
                .latitude(36.7804)
                .longitude(127.0031)
                .firstUserId(explorerA.getId())
                .build());

        Store s10 = storeRepository.save(Store.builder()
                .name("신정호수 뷰 베이커리")
                .address("충청남도 아산시 신정로 522")
                .hours("매일 09:30 - 22:00")
                .description("아산 신정호수의 사계절 풍경과 천연 발효빵을 함께 즐기는 대형 카페")
                .latitude(36.7705)
                .longitude(126.9822)
                .firstUserId(gongjuWalker.getId())
                .build());

        Store s11 = storeRepository.save(Store.builder()
                .name("서산 동부시장 게국지 본가")
                .address("충청남도 서산시 시장3길 14-2")
                .hours("매일 10:00 - 20:30")
                .description("서산 꽃게와 묵은지로 깊고 시원한 감칠맛을 낸 충남 향토 게국지 전문점")
                .latitude(36.7824)
                .longitude(126.4538)
                .firstUserId(null)
                .build());

        Store s12 = storeRepository.save(Store.builder()
                .name("부여 연잎밥 한정식")
                .address("충청남도 부여군 부여읍 궁남로 85")
                .hours("화-일 11:00 - 20:00")
                .description("궁남지 연잎 향이 은은하게 배어든 정갈한 백제 한정식 한 상")
                .latitude(36.2712)
                .longitude(126.9126)
                .firstUserId(null)
                .build());

        // 3. 방문 스탬프 시드 데이터
        List<StoreVisit> visits = List.of(
                StoreVisit.builder().user(explorerA).store(s1).visitedAt(LocalDateTime.now().minusDays(10)).build(),
                StoreVisit.builder().user(explorerA).store(s4).visitedAt(LocalDateTime.now().minusDays(8)).build(),
                StoreVisit.builder().user(explorerA).store(s6).visitedAt(LocalDateTime.now().minusDays(6)).build(),
                StoreVisit.builder().user(explorerA).store(s9).visitedAt(LocalDateTime.now().minusDays(4)).build(),
                StoreVisit.builder().user(explorerA).store(s2).visitedAt(LocalDateTime.now().minusDays(2)).build(),
                StoreVisit.builder().user(cheonanFoodie).store(s2).visitedAt(LocalDateTime.now().minusDays(9)).build(),
                StoreVisit.builder().user(cheonanFoodie).store(s3).visitedAt(LocalDateTime.now().minusDays(5)).build(),
                StoreVisit.builder().user(cheonanFoodie).store(s1).visitedAt(LocalDateTime.now().minusDays(3)).build(),
                StoreVisit.builder().user(gongjuWalker).store(s5).visitedAt(LocalDateTime.now().minusDays(7)).build(),
                StoreVisit.builder().user(gongjuWalker).store(s10).visitedAt(LocalDateTime.now().minusDays(3)).build(),
                StoreVisit.builder().user(westSeaLover).store(s7).visitedAt(LocalDateTime.now().minusDays(1)).build()
        );
        storeVisitRepository.saveAll(visits);

        // 4. 샘플 리뷰 시드 데이터
        List<Review> reviews = List.of(
                Review.builder().user(explorerA).store(s1).content("국물이 깔끔하고 순대가 정말 부드러워요! 병천 가면 꼭 들르는 곳입니다.").postedTime(LocalDateTime.now().minusDays(9)).build(),
                Review.builder().user(explorerA).store(s4).content("면발이 쫄깃하고 육수가 진해서 해장으로도 최고예요.").postedTime(LocalDateTime.now().minusDays(7)).build(),
                Review.builder().user(explorerA).store(s6).content("웨이팅이 조금 있었지만 불향 가득한 짬뽕 국물이 일품이었습니다.").postedTime(LocalDateTime.now().minusDays(5)).build(),
                Review.builder().user(explorerA).store(s9).content("온양온천 들렀다가 먹은 어죽! 비린 맛 전혀 없이 얼큰하고 든든해요.").postedTime(LocalDateTime.now().minusDays(3)).build(),
                Review.builder().user(cheonanFoodie).store(s2).content("돌가마에서 갓 나온 거북이빵이 정말 고소하고 맛있어요.").postedTime(LocalDateTime.now().minusDays(8)).build(),
                Review.builder().user(cheonanFoodie).store(s3).content("호두 휘낭시에랑 핸드드립 조합이 훌륭합니다. 분위기도 조용해요.").postedTime(LocalDateTime.now().minusDays(4)).build(),
                Review.builder().user(cheonanFoodie).store(s1).content("현지인 추천으로 왔는데 김치랑 순대 조합이 끝내줍니다.").postedTime(LocalDateTime.now().minusDays(2)).build(),
                Review.builder().user(gongjuWalker).store(s5).content("제민천 산책하다 들렀는데 알밤이 통째로 들어있어 선물용으로도 좋아요.").postedTime(LocalDateTime.now().minusDays(6)).build(),
                Review.builder().user(gongjuWalker).store(s10).content("신정호수 뷰가 시원하게 펼쳐져서 힐링하고 갑니다.").postedTime(LocalDateTime.now().minusDays(2)).build(),
                Review.builder().user(westSeaLover).store(s7).content("바지락이 산더미처럼 들어있어요! 대천항 오면 무조건 추천합니다.").postedTime(LocalDateTime.now().minusDays(1)).build(),
                Review.builder().user(explorerA).store(s11).content("서산 동부시장 구경하면서 먹은 게국지, 밥 두 공기 뚝딱했습니다.").postedTime(LocalDateTime.now().minusHours(12)).build()
        );
        reviewRepository.saveAll(reviews);

        log.info("Chungnam Explorer seed data initialized: {} users, {} stores, {} visits, {} reviews.",
                userRepository.count(), storeRepository.count(), storeVisitRepository.count(), reviewRepository.count());
    }
}
