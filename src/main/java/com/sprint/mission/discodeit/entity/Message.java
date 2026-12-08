package com.sprint.mission.discodeit.entity;

import java.util.UUID;

import java.io.Serializable;


public class Message implements Serializable{

    private static final long serialVersionUID = 1L;

    private final UUID id;
    private final Long createdAt;
    private Long updatedAt;

    private String content;
    private final UUID channelId; // 어느채널의 메시지 인지
    private final UUID authorId; // 누가 썻는지

    public Message(String content, UUID channelId, UUID authorId) {
        this.id = UUID.randomUUID();
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis(); // 수정된것이 없기때문에 null

        this.content = content;
        this.channelId = channelId;
        this.authorId = authorId;
    }

    public UUID getId() { return id; }
    public Long getCreatedAt() { return createdAt; }
    public Long getUpdatedAt() { return updatedAt; }
    public String getContent() {return content; }
    public UUID getChannelId() {return channelId; }
    public UUID getAuthorId() { return authorId; }

    public void update(String content) {
        this.content = content;
        this.updatedAt = System.currentTimeMillis();
    }

    @Override
    public String toString() {
        return "Message{id= " +id + ", ChannelId= '" + channelId +"', content='" +content + "'}";
    }

}
