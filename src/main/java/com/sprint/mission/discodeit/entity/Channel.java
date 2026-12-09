package com.sprint.mission.discodeit.entity;

import java.util.UUID;
import java.io.Serializable;

public class Channel implements Serializable  {
    private static final long serialVersionUID = 1L;
    private final UUID id;
    private final Long createdAt = System.currentTimeMillis();
    private Long updatedAt;


    private String channelName;
    private String description;
    private ChannelType type;
    public Channel(ChannelType type, String channelName, String description){
        this.id = UUID.randomUUID();
        this.channelName = channelName;
        this.description = description;
        this.updatedAt = System.currentTimeMillis();
        this.type =type;
    }

    public UUID getId() {
        return id;
    }

    public Long getUpdatedAt() {
        return updatedAt;
    }

    public String getChannelName() {
        return channelName;
    }

    public String getDescription() {
        return description;
    }

    public Long getCreatedAt() {
        return createdAt;
    }

    public ChannelType getType() {
        return type;
    }

    public void update(ChannelType type,String channelName, String description){
        this.type = type;
        this.channelName = channelName;
        this.description = description;
        this.updatedAt = System.currentTimeMillis();
    }
    @Override
    public String toString() {
        return "Channel{id=" + id + ", Channelname='" + channelName + "', Description='" + description + "'}";
    }


}





