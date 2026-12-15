package com.sprint.mission.discodeit.entity;

import lombok.Getter;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

@Getter
public class Channel implements Serializable {

    private static final long serialVersionUID = 1L;
    // 도메인 공통 필드
    private final UUID id;
    private final Instant createdAt;
    private Instant updatedAt;

    // Channel 만의 필드
    private ChannelType channelType;
    private String channelName;
    private String channelDesc;

    public Channel(ChannelType channelType, String channelName, String channelDesc){
        id = UUID.randomUUID();
        createdAt = Instant.now();
        this.channelType = channelType;
        this.channelName = channelName;
        this.channelDesc = channelDesc;
    }

    public void update(ChannelType channelType, String channelName, String channelDesc){
        this.channelType = channelType;
        this.channelName = channelName;
        this.channelDesc = channelDesc;
        updatedAt = Instant.now();
    }

    @Override
    public String toString() {
        return "Channel{" +
                "id=" + id +
                ", channelType=" + channelType +
                ", channelName='" + channelName +
                "', channelDesc='" + channelDesc + "'}";
    }
}
