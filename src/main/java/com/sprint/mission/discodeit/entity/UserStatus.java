package com.sprint.mission.discodeit.entity;

import lombok.Getter;

import java.io.Serial;
import java.io.Serializable;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Getter
public class UserStatus implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private static final Duration ONLINE_THRESHOLD = Duration.ofMinutes(5);

    // 공통 필드
    private final UUID id;
    private final Instant createdAt;
    private Instant updatedAt;

    // 고유 필드
    private final UUID userId;
    private Instant lastActiveAt;

    public UserStatus(UUID userId, Instant lastActiveAt) {
        this.id = UUID.randomUUID();
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
        this.userId = userId;
        this.lastActiveAt = lastActiveAt;
    }

    public void update(Instant lastActiveAt) {
        if (lastActiveAt != null && !lastActiveAt.equals(this.lastActiveAt)) {
            this.lastActiveAt = lastActiveAt;
            this.updatedAt = Instant.now();
        }
    }

    public boolean isOnline() {
        Instant threshold = Instant.now().minus(ONLINE_THRESHOLD);
        return lastActiveAt.isAfter(threshold);
    }

    @Override
    public String toString() {
        return "UserStatus{" +
                "id=" + id +
                ", userId=" + userId +
                ", lastActiveAt=" + lastActiveAt +
                ", online=" + isOnline() +
                '}';
    }
}
