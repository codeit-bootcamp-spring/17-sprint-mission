package com.sprint.mission.discodeit.entity;

import lombok.Getter;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

@Getter
public class Channel implements Serializable {
    private static final long serialVersionUID = 1L;

    //공통 필드
    private final UUID id;
    private final java.time.Instant createdAt;
    private java.time.Instant updatedAt;


    private ChannelType type;
    private String name;
    private String description;

    public Channel(ChannelType type, String name, String description) {
        // 생성자 매개변수 삭제
        this.id = UUID.randomUUID();
        this.createdAt = Instant.now();

        this.type = type;
        this.name = name;
        this.description = description;
    }

    public enum ChannelType {
        PUBLIC, PRIVATE
    }

    public void update(ChannelType type, String name, String description) {
        this.type = type;
        this.name = name;
        this.description = description;
        this.updatedAt = Instant.now();
    }
    @Override
    public String toString() {
        return "Channel{id= " +id + ", ChannelName= '" + name +"', description='" +description + "'}";
    }
}
