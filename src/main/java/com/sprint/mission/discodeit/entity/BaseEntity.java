package com.sprint.mission.discodeit.entity;

import lombok.Getter;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

//updatedAt이 없는 BinaryContent를 위해 확장
@Getter
public abstract class BaseEntity implements Serializable {

    private final UUID id;
    private final Instant createdAt;

    private static final long serialVersionUID = 1L;

    public BaseEntity(){
        this.id = UUID.randomUUID();
        this.createdAt = Instant.now();
    }
}
