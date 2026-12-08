package com.sprint.mission.discodeit.entity;

import java.io.Serializable;
import java.util.UUID;

public class Message implements Serializable {
    private static final long serialVersionUID = 1L;

    private final UUID id;
    private final Long createdAt;
    private Long updatedAt;

    private final UUID userId;
    private final UUID channelId;
    private String text;

    public Message(String text, UUID userId, UUID channelId) {
        this.id = UUID.randomUUID();
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = this.createdAt;

        this.text = text;
        this.userId = userId;
        this.channelId = channelId;
    }

    public void update(String text) {
        this.text = text;
        this.updatedAt = System.currentTimeMillis();
    }

    public UUID getId() {
        return this.id;
    }

    public UUID getChannelId() {
        return this.channelId;
    }

    public UUID getUserId() {
        return this.userId;
    }

    public Long getCreatedAt() {
        return this.createdAt;
    }

    public Long getUpdatedAt() {return this.updatedAt;}

    public String getText() {
        return this.text;
    }

    @Override
    public String toString() {
        return "Message { user : '" + userId + ", " + "channel : " + channelId +  "text : " + text +"' }";
    }

}
