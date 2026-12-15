package com.sprint.mission.discodeit.entity;
import java.util.UUID;
import java.io.Serializable;
import lombok.Getter;
import java.time.Instant;
import java.util.List;

@Getter
public class Message implements Serializable {
    private static final long serialVersionUID = 1L;

    private final UUID id;
    private final Instant createdAt;
    private Instant updatedAt;

    private String content;
    private final UUID channelId;
    private final UUID authorId;

    private List<UUID> attachmentIds;

    public Message(String content, UUID channelId, UUID authorId, List<UUID> attachmentIds) {
        this.id = UUID.randomUUID();
        this.createdAt = Instant.now();
        this.content = content;
        this.channelId = channelId;
        this.authorId = authorId;

        this.attachmentIds = attachmentIds;
    }

    public void update(String content) {
        this.content = content;
        this.updatedAt = Instant.now();
    }
    @Override
    public String toString() {
        return "Message{id=" + id
                + ", Content='" + content
                + "', ChannelId=" + channelId
                + ", authorId=" + authorId + "}";
    }
}
