package com.sprint.mission.discodeit.entity;

import lombok.Getter;

import java.util.UUID;

@Getter
public class Message extends Entity{
    private static final long serialVersionUID = 1L;

    private final UUID userId;
    private final UUID channelId;
    private String text;

    public Message(UUID userId, UUID channelId, String text){
        this.userId = userId;
        this.channelId = channelId;
        this.text = text;
    }

    public void updateText(String text){
        this.text = text;
        updateTimestamp();
    }

}
