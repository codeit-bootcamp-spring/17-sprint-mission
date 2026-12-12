package com.sprint.mission.discodeit.entity;

import lombok.Getter;

import java.io.Serializable;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Getter
public class ReadStatus implements Serializable {
    private static final long serialVersionUID = 1L;

    private UUID id;
    private Instant createAt;
    private Instant updateAt;

    private UUID userId;
    private UUID channelId;
    private Instant lastReadAt;

    public ReadStatus(UUID userId, UUID channelId, Instant lastReadAt){
        this.id = UUID.randomUUID();
        this.createAt = Instant.now();

        this.userId = userId;
        this.channelId = channelId;
        this.lastReadAt = lastReadAt;
    }

    public void update(Instant newLastReadAt){
        if(newLastReadAt != null && !newLastReadAt.equals(this.lastReadAt)){
            this.lastReadAt = newLastReadAt;
            this.updateAt = Instant.now();
        }
    }

    public boolean isOnline(){
        Instant fiveMinutesAgo = Instant.now().minus(Duration.ofMinutes(5));
        return lastReadAt.isAfter(fiveMinutesAgo);
    }
}
