package com.ictis.explorer.domain.review.entity;

import com.ictis.explorer.domain.store.entity.Store;
import com.ictis.explorer.domain.user.entity.User;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "reviews")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "store_id", nullable = false)
    private Store store;

    @Column(nullable = false, length = 1000)
    private String content;

    @Column(name = "posted_time", nullable = false, updatable = false)
    private LocalDateTime postedTime;

    @Builder
    public Review(User user, Store store, String content, LocalDateTime postedTime) {
        this.user = user;
        this.store = store;
        this.content = content;
        this.postedTime = postedTime != null ? postedTime : LocalDateTime.now();
    }
}
