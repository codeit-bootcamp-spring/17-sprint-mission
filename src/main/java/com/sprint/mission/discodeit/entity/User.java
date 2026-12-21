package com.sprint.mission.discodeit.entity;

import com.sprint.mission.discodeit.utils.ValidationUtils;
import lombok.Getter;
import org.jspecify.annotations.Nullable;

import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;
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
    private String username;    //유저이름
    private String email;
    private String password;

    @Nullable
    private UUID profileId;

    public User(String username, String email, String password, @Nullable UUID profileId) {
        ValidationUtils.requireNonBlank(username, "username");
        ValidationUtils.requireNonBlank(email, "email");
        ValidationUtils.requireNonBlank(password, "password");

        this.username = username;
        this.email = email;
        this.password = password;
        this.profileId = profileId;

        this.id = UUID.randomUUID();
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }

    public boolean update(String username, String email, String password, @Nullable UUID profileId) {
        ValidationUtils.requireNonBlank(username, "username");
        ValidationUtils.requireNonBlank(email, "email");
        ValidationUtils.requireNonBlank(password, "password");

        if (Objects.equals(this.username, username) &&
                Objects.equals(this.email, email) &&
                Objects.equals(this.password, password) &&
                Objects.equals(this.profileId, profileId)) {
            return false;
        }
        this.updatedAt = Instant.now();

        this.username = username;
        this.email = email;
        this.password = password;
        this.profileId = profileId;

        return true;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + '{' +
                username +
                '(' + id + ')' + ',' +
                " createdAt=" + createdAt + ',' +
                " updatedAt=" + updatedAt + ',' +
                " email=" + email +
                "}";
    }
}
