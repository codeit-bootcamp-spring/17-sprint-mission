package com.sprint.mission.discodeit.entity;

import java.util.UUID;

public class User {
    private final UUID id;
    private final Long createdAt;
    private Long updateAt;

    private final String userName;

    public User(String userName)
    {
        this.id = UUID.randomUUID();
        this.createdAt = System.currentTimeMillis();
        this.updateAt = this.createdAt;

        this.userName = userName;
    }

    public void update()
    {
        this.updateAt = System.currentTimeMillis();
    }

    public UUID getUserId() { return this.id;}
    public Long getCreatedAt() {return this.createdAt;}

    public String getName() {return this.userName;}




}
