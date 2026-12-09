package com.sprint.mission.discodeit.entity;

import lombok.Getter;

import java.io.Serializable;
import java.util.UUID;

@Getter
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

    @Override
    public String toString() {
        return "User { userName : '" + userName + "' }";
    }


}
