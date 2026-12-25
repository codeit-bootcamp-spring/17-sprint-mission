package com.sprint.mission.discodeit.entity;

import lombok.Getter;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;
import java.util.List;

@Getter
public class Message implements Serializable {
    private static final long serialVersionUID = 1L;

    private final UUID id;
    private final Instant createdAt;
    private Instant updatedAt;

    private final UUID channelId;
    private final UUID authorId;
    private String content;
    private List<UUID> attachmentIds;

    public Message(UUID channelId, UUID authorId, String content, List<UUID> attachmentIds){
        this.id = UUID.randomUUID();
        this.createdAt = Instant.now();
        this.channelId = channelId;
        this.authorId = authorId;
        this.content = content;
        this.attachmentIds = attachmentIds;
    }

    public void update(String content){
        this.content = content;
        this.updatedAt = Instant.now();
    }

    @Override
    public String toString(){
        return "Message{content=" + content + "}";
    }
}