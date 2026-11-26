package com.sprint.mission.discodeit.entity;

import java.util.UUID;

public class Channel {
    //공통 필드
    private final UUID id;
    private final Long createdAt;
    private Long updatedAt;


    private String type;
    private String name;
    private String description;

    public Channel(UUID id, Long createdAt, String type, String name, String description) {
        this.id = UUID.randomUUID();
        this.createdAt = System.currentTimeMillis();
        this.type = type;
        this.name = name;
        this.description = description;
    }
    public UUID getId() { return id; }
    public Long getCreatedAt() { return createdAt; }
    public String getType() {return type; }
    public String getName() { return name; }
    public String getDescription() { return description; }

    public enum ChannelType {
        PUBLIC, PRIVATE
    }

    public void update(String type, String name, String description) {
        this.type = type;
        this.name = name;
        this.description = description;
        this.updatedAt = System.currentTimeMillis();
    }
}
