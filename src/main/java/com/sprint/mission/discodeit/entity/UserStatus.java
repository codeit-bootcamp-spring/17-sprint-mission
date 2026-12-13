package com.sprint.mission.discodeit.entity;

import lombok.Getter;

import java.io.Serializable;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Getter
public class UserStatus implements Serializable {

    private static final long serialVersionUID = 1L;

    /*
    사용자 별 마지막으로 확인된 접속 시간을 표현
    사용자의 온라인 상태를 확인
    */

    // 도메인 공통 필드
    private final UUID id;
    private final Instant createdAt;
    private Instant updatedAt;

    // 누가 언제 마지막으로 접근했는지
    private final UUID userId;
    private Instant lastActiveAt;

    public UserStatus(UUID userId, Instant lastActiveAt){
        id = UUID.randomUUID();
        this.createdAt = Instant.now();
        this.userId = userId;
        this.lastActiveAt = lastActiveAt;
    }

    public void update(Instant lastActiveAt){
        if (lastActiveAt != null && !lastActiveAt.equals(this.lastActiveAt)){
            this.lastActiveAt = lastActiveAt;
            this.updatedAt = Instant.now();
        }

    }

    public boolean isOnline(){
        Instant now = Instant.now();

        if (lastActiveAt.isBefore(now)) {
            return Duration.between(lastActiveAt, now).toMinutes() <= 5;
        }
        return false;
    }
}
