package com.sprint.mission.discodeit.entity;

import lombok.Getter;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Getter
public class UserStatus extends Entity{

    private final UUID userId;
    private Instant lastUpdateAt;

    public UserStatus(UUID userId){
        this.userId = userId;
        this.lastUpdateAt = Instant.now();
    }

    public void updateLastUpdateAt(Instant newLastActiveAt){
        this.lastUpdateAt = newLastActiveAt;
        updateTimestamp();
    }

    public boolean isLoggedIn(){
        return lastUpdateAt.isAfter(Instant.now().minus(Duration.ofMinutes(5)));
    }
}
