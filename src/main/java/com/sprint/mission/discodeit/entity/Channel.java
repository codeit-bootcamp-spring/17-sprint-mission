package com.sprint.mission.discodeit.entity;

import java.io.Serializable;
import java.util.UUID;


public class Channel implements Serializable{
    private static final Long SerialVersionUID = 1L;
    private final UUID id;
    private final Long createdAt;
    private ChannelType type;
    private String name;
    private String description;
    private Long updatedAt;


    public Channel(ChannelType type, String name, String description) {
        this.id = UUID.randomUUID();
        this.createdAt = System.currentTimeMillis();
        this.type = type;
        this.name = name;
        this.description = description;
    }

    public UUID getId() {
        return id;
    }

    public Long getCreatedAt() {
        return createdAt;
    }

    public ChannelType getType() {
        return type;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Long getUpdatedAt() {
        return updatedAt;
    }

    public void update(String name, String description) {
        this.name = name;
        this.description = description;
        this.updatedAt = System.currentTimeMillis();
    }
}
