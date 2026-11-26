package com.sprint.mission.discodeit.entity;

import java.util.UUID;

public class Message {
    private final UUID id;
    private final Long createdAt;
    private Long updatedAt;

    private String text;

    public Message(String text)
    {
        this.id = UUID.randomUUID();
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = this.createdAt;

        this.text = text;
    }

    public void update(String text)
    {
        this.text = text;
        this.updatedAt = System.currentTimeMillis();
    }

    public UUID getId() {return this.id;}
    public Long getCreatedAt() {return this.createdAt;}
    public String getText() { return this.text; }

}
