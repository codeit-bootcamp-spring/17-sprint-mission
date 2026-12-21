package com.sprint.mission.discodeit.entity;

import lombok.Getter;

import java.util.List;
import java.util.UUID;

@Getter
public class Message extends Entity{
    private static final long serialVersionUID = 1L;

    private final UUID authorId;
    private final UUID channelId;
    private List<UUID> attachmentIds;
    private String content;

    public Message(UUID authorId, UUID channelId, List<UUID> attachmentIds, String content){
        this.authorId = authorId;
        this.channelId = channelId;
        this.attachmentIds = attachmentIds;
        this.content = content;
    }

    public void updateText(String text){
        this.content = text;
        updateTimestamp();
    }

    public void updateContents(List<UUID> attachmentIds){
        this.attachmentIds = attachmentIds;
        updateTimestamp();
    }

}
