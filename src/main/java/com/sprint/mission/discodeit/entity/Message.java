package com.sprint.mission.discodeit.entity;

import java.util.UUID;
import java.io.Serializable;
public class Message implements Serializable{
    private static final long serialVersionUID = 1L;   // 클래스 버전 번호
    private final UUID id;
    private final Long createdAt;
    private Long updatedAt;


    private String content;
    private UUID channelId;
    private UUID authorId;

    public Message(UUID channelId, UUID authorId, String content) {
        this.content = content;
        this.id = UUID.randomUUID();
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
        this.authorId = authorId;
        this.channelId = channelId;
    }

    public UUID getId() {
        return id;
    }

    public Long getCreatedAt() {
        return createdAt;
    }

    public Long getUpdatedAt() {
        return updatedAt;
    }

    public String getContent() {
        return content;
    }

    public UUID getChannelId() {
        return channelId;
    }

    public UUID getAuthorId() {
        return authorId;
    }

    public void update(String content) {
        this.content = content;
        this.updatedAt = System.currentTimeMillis();
    }

    @Override
    public String toString() {
        return "User{id=" + id + ", ChannelId='" + channelId + "', authorId'" + authorId + "', content'" + content + "'}";
    }


}