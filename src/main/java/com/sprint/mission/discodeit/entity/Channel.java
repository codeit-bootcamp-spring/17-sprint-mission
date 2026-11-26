package com.sprint.mission.discodeit.entity;

import java.util.UUID;

public class Channel {
    private final UUID id;

    private final Long createdAt;

    private Long updatedAt;

    private String channelName;

    public Channel(String channelName)
    {
        this.id = UUID.randomUUID();
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = this.createdAt;

        this.channelName = channelName;
    }

    public UUID getChannelId() {return this.id;}
    public Long getCreatedAt() {return this.createdAt;}
    public String getChannelName() {return this.channelName;}

    public void update(String channelName)
    {
        this.updatedAt = System.currentTimeMillis();

        this.channelName = channelName;
    }



}
