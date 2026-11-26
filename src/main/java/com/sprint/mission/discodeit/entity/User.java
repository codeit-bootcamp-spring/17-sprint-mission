package com.sprint.mission.discodeit.entity;

import java.util.UUID;

public class User {
    private final UUID id;
    private final Long createdAt;
    private Long updateAt;

    private String userName;

    public User(String userName)
    {
        this.id = UUID.randomUUID();
        this.createdAt = System.currentTimeMillis();
        this.updateAt = this.createdAt;

        this.userName = userName;
    }

    public void update(String userName)
    {
        this.userName = userName;
        this.updateAt = System.currentTimeMillis();
    }

    public UUID getUserId() { return this.id;}
    public Long getCreatedAt() {return this.createdAt;}

    public String getUserName() {return userName;}




}
