package com.sprint.mission.discodeit.entity;

import lombok.Getter;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

@Getter
public class User implements Serializable {
    private final UUID id;
    private final Instant createdAt;
    private Instant updatedAt;

    private static final long serialVersionUID = 1L;

    private String userName;

    public User(String userName) {
        this.id = UUID.randomUUID();
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;

        this.userName = userName;
    }

    public void update(String userName) {
        this.userName = userName;
        this.updatedAt = Instant.now();
    }

    @Override
    public String toString() {
        return "User { userName : '" + userName + "' }";
    }


}
