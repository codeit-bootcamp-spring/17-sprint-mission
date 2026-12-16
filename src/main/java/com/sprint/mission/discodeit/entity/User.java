package com.sprint.mission.discodeit.entity;

import lombok.Getter;

import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

@Getter
public class User implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    /// 도메인 공통 필드
    private final UUID id;
    private final Instant createdAt;
    private Instant updatedAt;

    /// 유저 프로필
    private String name;    //유저이름
    private String email;
    private String password;

    private UUID profileId;

    public User(String name, String email, String password, UUID profileId, Instant createdAt) {
        this.id = UUID.randomUUID();
        this.name = name;
        this.email = email;
        this.password = password;
        this.createdAt = createdAt;
        this.profileId = profileId;
        this.updatedAt = this.createdAt;
    }

    public User update(String name, String email, String password, UUID profileId, Instant updatedAt) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.updatedAt = updatedAt;
        this.profileId = profileId;
        return this;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + '{' +
                name +
                '(' + id + ')' + ',' +
                " createdAt=" + createdAt + ',' +
                " updatedAt=" + updatedAt + ',' +
                " email=" + email + ',' +
                " password=" + password +
                "}";
    }
}
