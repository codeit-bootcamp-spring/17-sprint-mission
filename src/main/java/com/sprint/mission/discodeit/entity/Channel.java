package com.sprint.mission.discodeit.entity;

import lombok.Getter;

import java.io.Serializable;
import java.util.UUID;

@Getter
public class Channel implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum ChannelType {PUBLIC, PRIVATE, DM}

    private final UUID id;

    private final Long createdAt;

    private Long updatedAt;

    private String channelName;
    private ChannelType channelType;

    public Channel(ChannelType channelType, String channelName) {
        this.id = UUID.randomUUID();
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = this.createdAt;

        this.channelName = channelName;
        this.channelType = channelType;
    }

    public void update(String channelName, ChannelType channelType) {
        this.updatedAt = System.currentTimeMillis();

        this.channelName = channelName;
        this.channelType = channelType;
    }

    @Override
    public String toString() {
        return "Channel { channelType : '" + channelType + ", " + "channelName : " + channelName + "' }";
    }


}
