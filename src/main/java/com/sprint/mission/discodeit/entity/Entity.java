package com.sprint.mission.discodeit.entity;

import lombok.Getter;

import java.time.Instant;

@Getter
public abstract class Entity extends BaseEntity {
    private static final long serialVersionUID = 1L;
    private Instant updatedAt;

    public void updateTimestamp(){
        updatedAt = Instant.now();
    }

    public Entity(){
        this.updatedAt = getCreatedAt();
    }

}
