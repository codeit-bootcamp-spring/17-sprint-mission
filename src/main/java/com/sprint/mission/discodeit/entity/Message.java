package com.sprint.mission.discodeit.entity;

import lombok.Getter;

import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Getter
public class Message  implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    /// 도메인 공통 필드
    private final UUID id;
    private final Instant createdAt;
    private Instant updatedAt;

    private String content;
    private UUID authorId;
    private UUID channelId;

    private List<UUID> attachmentIds;

    public Message(String content, UUID authorId, UUID channelId, List<UUID> attachmentIds, Instant createdAt) {
        this.id = UUID.randomUUID();
        this.content = content;
        this.authorId = authorId;
        this.channelId = channelId;
        this.attachmentIds = attachmentIds;

        this.createdAt = createdAt;
        this.updatedAt = this.createdAt;
    }

    public Message update(String content, Instant updatedAt) {
        this.content = content;
        this.updatedAt = updatedAt;
        return this;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + '{' +
                '(' + id + ')' + ',' +
                " createdAt=" + createdAt + ',' +
                " updatedAt=" + updatedAt + ',' +
                " content=" + content + ',' +
                " authorId=" + authorId + ')' + ',' +
                " channelId=" + channelId + ')' +
                "}";
    }
}
