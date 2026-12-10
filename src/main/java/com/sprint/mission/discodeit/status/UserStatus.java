package com.sprint.mission.discodeit.status;

import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.service.UserService;
import lombok.Getter;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Getter
public class UserStatus {
    private final UUID id;
    private final UUID userId;

    private final Instant createdAt;
    private Instant updateAt;
    private Instant lastActiveAt;

    public UserStatus(User user, Instant lastActiveAt){
        this.id = UUID.randomUUID();
        this.userId = user.getId();
        this.createdAt = Instant.now();
        this.updateAt = createdAt;
        this.lastActiveAt = lastActiveAt;
    }

    public void update(Instant newActiveAt) {
        if (!newActiveAt.equals(this.lastActiveAt)) {
            this.lastActiveAt = newActiveAt;
        }
        this.updateAt = Instant.now();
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
