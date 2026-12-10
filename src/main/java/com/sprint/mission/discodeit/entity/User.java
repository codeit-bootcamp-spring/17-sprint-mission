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
    private String userEmail;
    private String password;
    private UUID profileId;

    public User(String userName, String userEmail, String password, UUID profileId) {
        this.id = UUID.randomUUID();
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;

        this.userName = userName;
        this.userEmail = userEmail;
        this.password = password;
        this.profileId = profileId;
    }

    public void update(String userName, String userEmail, UUID profileId) {
        this.userName = userName;
        this.userEmail = userEmail;
        this.profileId = profileId;
        this.updatedAt = Instant.now();
    }

    @Override
    public String toString() {
        return "User { userName : '" + userName + "' }";
    }


}
