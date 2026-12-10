package com.sprint.mission.discodeit.status;

import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.User;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Getter
public class ReadStatus {
    private final UUID id;
    private final UUID userId;
    private final UUID channelId;

    private final Instant createdAt;
    private Instant updatedAt;

    public ReadStatus(UUID userId, UUID channelId, Instant channelCratedAt){
        this.id = UUID.randomUUID();
        this.userId = userId;
        this.channelId = channelId;
        this.createdAt = Instant.now();
        this.updatedAt = createdAt;
    }

    public void update() {
        this.updatedAt = Instant.now();
    }

    @Override
    public String toString(){
        return "ReadStatus { 유저 ID : " + userId + ", " + "채널 ID : " + channelId + ", " +"생성된 시간 : " + createdAt + "}";
    }

}
