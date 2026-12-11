package com.ictis.explorer.domain.store.entity;

import com.ictis.explorer.domain.review.entity.Review;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "stores")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Store {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 255)
    private String address;

    @Column(nullable = false, length = 120)
    private String hours;

    @Column(nullable = false, length = 500)
    private String description;

    @Column(nullable = false)
    private Double latitude;

    @Column(nullable = false)
    private Double longitude;

    @Column(name = "first_user_id")
    private Long firstUserId;

    @OneToMany(mappedBy = "store", fetch = FetchType.LAZY)
    @OrderBy("postedTime DESC")
    private List<Review> reviews = new ArrayList<>();

    @OneToMany(mappedBy = "store", fetch = FetchType.LAZY)
    private List<StoreFavorite> favorites = new ArrayList<>();

    @Builder
    public Store(
            String name,
            String address,
            String hours,
            String description,
            Double latitude,
            Double longitude,
            Long firstUserId
    ) {
        this.name = name;
        this.address = address;
        this.hours = hours;
        this.description = description;
        this.latitude = latitude;
        this.longitude = longitude;
        this.firstUserId = firstUserId;
    }

    public boolean assignFirstUserIfAbsent(Long userId) {
        if (this.firstUserId == null) {
            this.firstUserId = userId;
            return true;
        }
        return false;
    }
}
