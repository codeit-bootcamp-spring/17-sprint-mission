package com.sprint.mission.discodeit.entity;

import java.util.UUID;

public class Message {
    private final UUID authorId;
    private final UUID channelId;
    private String content;

    public Message(String content) {
        this.content = content;
        this.channelId = UUID.randomUUID();
        this.authorId = UUID.randomUUID();
    }

    public UUID getAuthorId() {
        return authorId;
    }

    public UUID getChannelId() {
        return channelId;
    }

    public String getContent() {
        return content;
    }

}
