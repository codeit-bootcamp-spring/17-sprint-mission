package com.sprint.mission.discodeit.entity;

import lombok.Getter;

import java.io.Serializable;
import java.util.UUID;
import java.time.Instant;

@Getter
public class Channel implements Serializable {
    private static final long serialVersionUID = 1L;
    private final UUID id;
    private final Instant createdAt;
    private Instant updatedAt;
    private final ChannelType type;
    private String channelname;
    private String description;

    public Channel(ChannelType type, String channelname, String description) {
        this.id = UUID.randomUUID();
        this.createdAt = Instant.now();
        this.type = type;
        this.channelname = channelname;
        this.description = description;
    }

    public void update(String channelname, String description){
        this.updatedAt = Instant.now();
        this.channelname = channelname;
        this.description = description;
    }
    @Override
    public  String toString() {
        return "Channel{name='" + channelname + "'type='" + type + "'description='" + description + "'}";
    }
}