package com.sprint.mission.discodeit.entity;

import java.io.Serializable;
import java.util.UUID;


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

    public UUID getId() {
        return this.id;
    }

    public Long getCreatedAt() {
        return this.createdAt;
    }

    public Long getUpdatedAt() {return this.updatedAt;}

    public String getChannelName() {
        return this.channelName;
    }

    public ChannelType getChannelType() {
        return this.channelType;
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
