package com.sprint.mission.discodeit.entity;

import lombok.Getter;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

@Getter
public class Message implements Serializable {
    private static final long serialVersionUID = 1L;

    private final UUID id;
    private final Instant createdAt;
    private Instant updatedAt;

    private final UUID userId;
    private final UUID channelId;
    private String text;

    public Message(String text, UUID userId, UUID channelId) {
        this.id = UUID.randomUUID();
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;

        this.text = text;
        this.userId = userId;
        this.channelId = channelId;
    }

    public void update(String text) {
        this.text = text;
        this.updatedAt = Instant.now();
    }


    @Override
    public String toString() {
        return "Message { user : '" + userId + ", " + "channel : " + channelId +  "text : " + text +"' }";
    }

}
