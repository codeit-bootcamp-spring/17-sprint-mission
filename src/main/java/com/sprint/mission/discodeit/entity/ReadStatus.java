package com.sprint.mission.discodeit.entity;

import com.sprint.mission.discodeit.utils.ValidationUtils;
import lombok.Getter;
import org.jspecify.annotations.Nullable;

import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Getter
public class ReadStatus implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    /// 도메인 공통 필드
    private final UUID id;
    private final Instant createdAt;
    private Instant updatedAt;

    private final UUID userId;
    private final UUID channelId;

    @Nullable
    private Instant lastReadAt;

    public ReadStatus(UUID userId, UUID channelId, @Nullable Instant lastReadAt) {
        ValidationUtils.requireNonNull(userId, "userId");
        ValidationUtils.requireNonNull(channelId, "channelId");

        this.id = UUID.randomUUID();
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;

        this.userId = userId;
        this.channelId = channelId;
        this.lastReadAt = lastReadAt;
    }

    public boolean update(Instant lastReadAt) {
        ValidationUtils.requireNonNull(lastReadAt, "lastReadAt");

        if (Objects.equals(this.lastReadAt, lastReadAt)) {
            return false;
        }
        this.updatedAt = Instant.now();

        this.lastReadAt = lastReadAt;
        return true;
    }
}
