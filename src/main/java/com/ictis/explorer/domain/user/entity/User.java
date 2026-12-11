package com.ictis.explorer.domain.user.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false, length = 50)
    private String nickname;

    @Column(nullable = false, length = 255)
    private String password;

    @Column(name = "consumer_type", nullable = false, length = 50)
    private String consumerType;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Builder
    public User(String username, String nickname, String password, String consumerType) {
        this.username = username;
        this.nickname = nickname;
        this.password = password;
        this.consumerType = (consumerType == null || consumerType.isBlank()) ? "초보 탐험가" : consumerType;
        this.createdAt = LocalDateTime.now();
    }

    public void refreshConsumerType(long stampCount, long reviewCount) {
        if (stampCount >= 5 || reviewCount >= 5) {
            this.consumerType = "충남 마스터";
        } else if (reviewCount >= 3) {
            this.consumerType = "미식가";
        } else if (stampCount >= 2) {
            this.consumerType = "충남 탐험가";
        } else {
            this.consumerType = "초보 탐험가";
        }
    }
}
