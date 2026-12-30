package com.sprint.mission.discodeit.entity;

import com.sprint.mission.discodeit.exception.BusinessException;
import com.sprint.mission.discodeit.exception.BusinessErrorCode;
import com.sprint.mission.discodeit.utils.ValidationUtils;
import lombok.Getter;
import org.jspecify.annotations.Nullable;

import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Getter
public class Channel implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    /// 도메인 공통 필드
    private final UUID id;
    private final Instant createdAt;
    private Instant updatedAt;

    private final ChannelType type;
    @Nullable
    private String name;
    @Nullable
    private String description;

    private Channel(ChannelType type, @Nullable String name, @Nullable String description) {
        ValidationUtils.requireNonNull(type, "type");

        this.id = UUID.randomUUID();
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;

        this.type = type;
        this.name = name;
        this.description = description;
    }

    public static Channel createPublic(String name, String description) {
        ValidationUtils.requireNonBlank(name, "name");
        ValidationUtils.requireNonNull(description, "description");

        return new Channel(ChannelType.PUBLIC, name, description);
    }

    public static Channel createPrivate() {
        return new Channel(ChannelType.PRIVATE, null, null);
    }

    public boolean update(String name, String description) {
        if (this.type == ChannelType.PRIVATE) {
            throw new BusinessException(BusinessErrorCode.PRIVATE_CHANNEL_UPDATE_NOT_ALLOWED);
        }
        ValidationUtils.requireNonBlank(name, "name");
        ValidationUtils.requireNonNull(description, "description");

        if (Objects.equals(this.name, name) &&
                Objects.equals(this.description, description)) {
            return false;
        }

        this.updatedAt = Instant.now();

        this.name = name;
        this.description = description;
        return true;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + '{' +
                "id=" + id +
                ", type=" + type +
                ", name=" + name +
                ", description=" + description +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}
