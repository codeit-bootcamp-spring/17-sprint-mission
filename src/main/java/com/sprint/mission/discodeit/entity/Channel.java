package com.sprint.mission.discodeit.entity;

import lombok.Getter;

import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

@Getter
public class Channel implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    
    /// 도메인 공통 필드
    private final UUID id;
    private final Instant createdAt;
    private Instant updatedAt;

    private ChannelType type;
    private String name;
    private String description;

    public Channel(ChannelType type, String name, String description, Instant createdAt) {
        this.id = UUID.randomUUID();
        this.type = type;
        this.name = name;
        this.description = description;
        this.createdAt = createdAt;
        this.updatedAt = this.createdAt;
    }

    public Channel update(ChannelType type, String name, String serverId, Instant updatedAt) {
        this.type = type;
        this.name = name;
        this.description = serverId;
        this.updatedAt = updatedAt;
        return this;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + '{' +
                name +
                '(' + id + ')' + ',' +
                " createdAt=" + createdAt + ',' +
                " updatedAt=" + updatedAt + ',' +
                " description=" + description + ')' +
                "}";
    }
}
