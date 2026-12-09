package com.sprint.mission.discodeit.status;

import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.service.UserService;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

@Getter
public class UserStatus {
    private final UUID id;
    private final UUID userId;

    private final Instant createdAt;
    private Instant updateAt;

    public UserStatus(User user){
        this.id = UUID.randomUUID();
        this.userId = user.getId();
        this.createdAt = Instant.now();
        this.updateAt = createdAt;
    }
}
