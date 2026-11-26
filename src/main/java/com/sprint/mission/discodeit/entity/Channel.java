package com.sprint.mission.discodeit.entity;

import java.util.UUID;

public class Channel {
    private final UUID id;

    private final Long createdAt;

    private Long updatedAt;

    public Channel()
    {
        this.id = UUID.randomUUID();
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = this.createdAt;
    }

    public UUID getId() {return this.id;}
    public Long getCreatedAt() {return this.createdAt;}

    public void update()
    {
        this.updatedAt = System.currentTimeMillis();
    }



}
