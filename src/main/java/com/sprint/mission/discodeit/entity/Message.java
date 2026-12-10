package com.sprint.mission.discodeit.entity;

import lombok.Getter;

import java.io.Serializable;
import java.util.List;
import java.util.UUID;
import java.time.Instant;

@Getter
public class Message implements Serializable {
    private static final long serialVersionUID = 1L;
    private final UUID id;
    private final Instant createdAt;
    private Instant updatedAt;
    private String content;
    private UUID channelId;
    private UUID authorId;
    private List<UUID> attachmentIds;

    public Message(String content, UUID chanelId, UUID authorId, List<UUID> attachmentIds) {
        this.id = UUID.randomUUID();
        this.createdAt =Instant.now();
        this.content = content;
        this.channelId = chanelId;
        this.authorId = authorId;
        this.attachmentIds = attachmentIds;
    }

    public void update(String content){
        this.content = content;
        this.updatedAt = Instant.now();
    }
    @Override
    public  String toString() {
        return "Message{ChanelId='" + channelId + "'AuthorId='" + authorId + "'Content='" + content + "'}";
    }
}
