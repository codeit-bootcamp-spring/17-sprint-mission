package com.sprint.mission.discodeit.entity;

import java.io.Serializable;

import java.util.UUID;

public class Message implements Serializable {
    private static final long serialVersionUID = 1L;

    private final UUID id;
    private final Long createdAt;
    private Long updatedAt;

    private final UUID channelId;
    private final UUID authorId;
    private String content;

    public Message(UUID channelId, UUID authorId, String content){
        this.id = UUID.randomUUID();
        this.createdAt = System.currentTimeMillis();
        this.channelId = channelId;
        this.authorId = authorId;
    }


    public UUID getId() {return id;}
    public Long getCreatedAt() {return createdAt;}
    public Long getUpdatedAt() {return updatedAt;}
    public UUID getChannelId() {return channelId;}
    public UUID getAuthorId() {return authorId;}
    public String getContent() {return content;}

    public void update(String content){
        this.content = content;
        this.updatedAt = System.currentTimeMillis();
    }

    @Override
    public String toString(){
        return "Message{content=" + content + "}";
    }
}