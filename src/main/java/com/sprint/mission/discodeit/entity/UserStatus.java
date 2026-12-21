package com.sprint.mission.discodeit.entity;

import com.sprint.mission.discodeit.utils.ValidationUtils;
import lombok.Getter;

import java.io.Serial;
import java.io.Serializable;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Getter
public class UserStatus implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    /// 도메인 공통 필드
    private final UUID id;
    private final Instant createdAt;
    private Instant updatedAt;

    private final UUID userId;
    private Instant lastActiveAt;

    public UserStatus(UUID userId, Instant lastActiveAt) {
        ValidationUtils.requireNonNull(userId, "userId");
        ValidationUtils.requireNonNull(lastActiveAt, "lastActiveAt");

        this.id = UUID.randomUUID();
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;

        this.userId = userId;
        this.lastActiveAt = lastActiveAt;
    }

    public boolean update(Instant lastActiveAt) {
        ValidationUtils.requireNonNull(lastActiveAt, "lastActiveAt");

        if (Objects.equals(this.lastActiveAt, lastActiveAt)) {
            return false;
        }
        this.updatedAt = Instant.now();

        this.lastActiveAt = lastActiveAt;
        return true;
    }

    public boolean isOnline() {
        return Duration.between(lastActiveAt, Instant.now())
                .compareTo(Duration.ofMinutes(5)) < 0;
    }
}
