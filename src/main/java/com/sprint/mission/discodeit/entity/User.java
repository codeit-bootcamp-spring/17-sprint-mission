package com.sprint.mission.discodeit.entity;

import lombok.Getter;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

@Getter
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    // 도메인 공통 필드
    private final UUID id;
    private final Instant createdAt;
    private Instant updatedAt;

    // User 만의 필드
    private String username;
    private String email;
    private String password;

    private UUID profileId;

    public User(String username, String email, String password, UUID profileId){
        id = UUID.randomUUID();
        createdAt = Instant.now();
        this.username = username;
        this.email = email;
        this.password = password;
        this.profileId = profileId;
    }

    public void update(String username, String email, String password, UUID profileId){
        this.username = username;
        this.email = email;
        this.password = password;
        this.profileId = profileId;
        updatedAt = Instant.now();
    }

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", username='" + username +
                "', email='" + email +
                "'}";
    }
}
