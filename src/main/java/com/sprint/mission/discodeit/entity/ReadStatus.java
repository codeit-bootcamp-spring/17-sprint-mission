package com.sprint.mission.discodeit.entity;

import lombok.Getter;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

@Getter
public class ReadStatus implements Serializable {

    private static final long serialVersionUID = 1L;

    /*
    사용자가 채널 별 마지막으로 메시지를 읽은 시간
    각 채널에 읽지 않은 메시지를 확인
    */

    // 도메인 공통 필드
    private final UUID id;
    private final Instant createdAt;
    private Instant updatedAt;

    private final UUID userId;
    private final UUID channelId;
    private Instant lastReadAt;

    public ReadStatus(UUID userId, UUID channelId, Instant lastReadAt){
        id = UUID.randomUUID();
        this.createdAt = Instant.now();
        this.userId = userId;
        this.channelId = channelId;
        this.lastReadAt = lastReadAt;
    }

    public void update(Instant lastReadAt){
        if (lastReadAt != null && !lastReadAt.equals(this.lastReadAt)){
            this.lastReadAt = lastReadAt;
            this.updatedAt = Instant.now();
        }

    }

}
