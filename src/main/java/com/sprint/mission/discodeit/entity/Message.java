package com.sprint.mission.discodeit.entity;

import com.sprint.mission.discodeit.utils.ValidationUtils;
import lombok.Getter;

import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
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
    private final UUID authorId;
    private final UUID channelId;

    private final List<UUID> attachmentIds;

    public Message(String content, UUID authorId, UUID channelId, List<UUID> attachmentIds) {
        ValidationUtils.requireNonEmpty(content, "content");
        ValidationUtils.requireNonNull(authorId, "authorId");
        ValidationUtils.requireNonNull(channelId, "channelId");
        ValidationUtils.requireNonNull(attachmentIds, "attachmentIds");

        this.id = UUID.randomUUID();
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;

        this.content = content;
        this.authorId = authorId;
        this.channelId = channelId;
        this.attachmentIds = List.copyOf(attachmentIds);
    }

    public boolean update(String content) {
        ValidationUtils.requireNonEmpty(content, "content");

        if(Objects.equals(this.content, content)) {
            return false;
        }
        this.updatedAt = Instant.now();

        this.content = content;
        return true;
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
