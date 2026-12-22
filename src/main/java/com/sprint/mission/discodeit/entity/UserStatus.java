package com.sprint.mission.discodeit.entity;

import lombok.Getter;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Getter
public class UserStatus extends Entity{
    private static final long serialVersionUID = 1L;

    private final UUID userId;
    private Instant lastActiveAt;

    public UserStatus(UUID userId){
        this.userId = userId;
        this.lastActiveAt = Instant.now();
    }

    public void updateLastUpdateAt(Instant newLastActiveAt){
        this.lastActiveAt = newLastActiveAt;
        updateTimestamp();
    }

    public boolean isOnline(){
        return lastActiveAt.isAfter(Instant.now().minus(Duration.ofMinutes(5)));
    }
}
