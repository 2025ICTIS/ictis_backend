package com.ictis.explorer.domain.store.entity;

import com.ictis.explorer.domain.user.entity.User;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "store_visits",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_store_visits_user_store",
                columnNames = {"user_id", "store_id"}
        )
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class StoreVisit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "store_id", nullable = false)
    private Store store;

    @Column(name = "visited_at", nullable = false, updatable = false)
    private LocalDateTime visitedAt;

    @Builder
    public StoreVisit(User user, Store store, LocalDateTime visitedAt) {
        this.user = user;
        this.store = store;
        this.visitedAt = visitedAt != null ? visitedAt : LocalDateTime.now();
    }
}
