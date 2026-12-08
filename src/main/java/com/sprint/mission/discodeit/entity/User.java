package com.sprint.mission.discodeit.entity;

import java.io.Serializable;
import java.util.UUID;

public class User implements Serializable {
    private final UUID id;
    private final Long createdAt;
    private Long updatedAt;

    private static final long serialVersionUID = 1L;

    private String userName;

    public User(String userName) {
        this.id = UUID.randomUUID();
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = this.createdAt;

        this.userName = userName;
    }

    public void update(String userName) {
        this.userName = userName;
        this.updatedAt = System.currentTimeMillis();
    }

    public UUID getId() {
        return this.id;
    }

    public Long getCreatedAt() {
        return this.createdAt;
    }

    public Long getUpdatedAt() {return this.updatedAt;}

    public String getUserName() {
        return userName;
    }

    @Override
    public String toString() {
        return "User { userName : '" + userName + "' }";
    }


}
