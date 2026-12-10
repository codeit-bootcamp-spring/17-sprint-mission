package com.sprint.mission.discodeit.entity;

import lombok.Getter;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import java.io.Serializable;

@Getter
public class Message implements Serializable{

    private static final long serialVersionUID = 1L;

    private final UUID id;
    private final java.time.Instant createdAt;
    private java.time.Instant updatedAt;

    private String content;
    private final UUID channelId; // 어느채널의 메시지 인지
    private final UUID authorId; // 누가 썻는지
    private List<UUID> attachmentIds;

    public Message(String content, UUID channelId, UUID authorId, List<UUID> attachmentIds) {
        this.id = UUID.randomUUID();
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now(); // 수정된것이 없기때문에 null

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
        return "Message{id= " +id + ", ChannelId= '" + channelId +"', content='" +content + "'}";
    }

}
