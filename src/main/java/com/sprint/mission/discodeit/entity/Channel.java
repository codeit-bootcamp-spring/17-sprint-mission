package com.sprint.mission.discodeit.entity;

import java.io.Serializable;
import java.util.UUID;


public class Channel implements Serializable {
    private static final long serialVersionUID = 1L;

    //공통 필드
    private final UUID id;
    private final Long createdAt;
    private Long updatedAt;


    private ChannelType type;
    private String name;
    private String description;

    public Channel(ChannelType type, String name, String description) {
        // 생성자 매개변수 삭제
        this.id = UUID.randomUUID();
        this.createdAt = System.currentTimeMillis();

        this.type = type;
        this.name = name;
        this.description = description;
    }
    public UUID getId() { return id; }
    public Long getCreatedAt() { return createdAt; }
    public ChannelType getType() {return type; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public Long getUpdatedAt() {return updatedAt; }

    public enum ChannelType {
        PUBLIC, PRIVATE
    }

    public void update(ChannelType type, String name, String description) {
        this.type = type;
        this.name = name;
        this.description = description;
        this.updatedAt = System.currentTimeMillis();
    }
    @Override
    public String toString() {
        return "Channel{id= " +id + ", ChannelName= '" + name +"', description='" +description + "'}";
    }
}
