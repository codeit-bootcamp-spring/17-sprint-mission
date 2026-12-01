package com.sprint.mission.discodeit.entity;

import java.util.UUID;

//import java.io.Serializable;
//
//public class Channel implements Serializable{
//    private static final long serialVersionUID = 1L;
//}

public class Channel {
    //공통 필드
    private final UUID id;
    private final Long createdAt;
    private Long updatedAt;


    private String type;
    private String name;
    private String description;

    public Channel(String type, String name, String description) {
        // 생성자 매개변수 삭제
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
    public Long getUpdatedAt() {return updatedAt; }

    public enum ChannelType {
        PUBLIC, PRIVATE
    }

    public void update(String type, String name, String description) {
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
