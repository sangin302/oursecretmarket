package com.a306.osm.domain.user.entity;

import com.a306.osm.global.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "users")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User extends BaseEntity {

    @Column(name = "uuid", columnDefinition = "BINARY(16)", nullable = false, unique = true)
    private UUID uuid;

    @Column(name = "name", length = 50, nullable = false)
    private String name;

    @Email
    @Column(name = "email", length = 100, nullable = false, unique = true)
    private String email;

    @Column(name = "nickname", length = 30, nullable = false, unique = true)
    private String nickname;

    @Column(name = "password", length = 64)
    private String password;

    @Column(name = "grade", columnDefinition = "TINYINT", nullable = false)
    private int grade;

    @Column(name = "class", length = 10, nullable = false)
    private String className;

    @Column(name = "image_url", length = 255)
    private String imageUrl;

    @Column(name = "ssal", nullable = false)
    private int ssal;

    @Column(name = "accumulated_ssal", nullable = false)
    private int accumulatedSsal;

    @Enumerated(EnumType.STRING)
    @Column(name = "provider")
    private Provider provider;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @Column(name = "bool_blocked", nullable = false)
    private boolean boolBlocked;

    @Column(name = "block_started_at")
    private LocalDateTime blockStartedAt;

    @Column(name = "block_expired_at")
    private LocalDateTime blockExpiredAt;

    @Column(name = "quiz_streak", columnDefinition = "SMALLINT", nullable = false)
    private int quizStreak;

    @Column(name = "bool_active", nullable = false)
    private boolean boolActive;

    @Column(name = "school_id", columnDefinition = "SMALLINT", nullable = false)
    private int schoolId;
}
