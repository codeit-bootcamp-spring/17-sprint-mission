package com.sprint.mission.discodeit.status;

import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.service.UserService;
import lombok.Getter;

import java.io.Serializable;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Getter
public class UserStatus implements Serializable {
    private static final long serialVersionUID = 1L;
    private final UUID id;
    private final UUID userId;


    private final Instant createdAt;
    private Instant updatedAt;
    private Instant lastActiveAt;

    public UserStatus(UUID userId, Instant lastActiveAt){
        this.id = UUID.randomUUID();
        this.userId = userId;
        this.createdAt = Instant.now();
        this.updatedAt = createdAt;
        this.lastActiveAt = lastActiveAt;
    }

    public void update(Instant newActiveAt) {
        if (!newActiveAt.equals(this.lastActiveAt)) {
            this.lastActiveAt = newActiveAt;
        }
        this.updatedAt = Instant.now();
    }

    public boolean isOnline(){
        Instant fiveMinutesAgo = Instant.now().minus(Duration.ofMinutes(5));
        return lastActiveAt.isAfter(fiveMinutesAgo);
    }

    @Override
    public String toString(){
        return "유저 스테이터스 { 유저 ID : " + userId + ", " + "생성된 시간 : " + createdAt + "}";
    }
}
