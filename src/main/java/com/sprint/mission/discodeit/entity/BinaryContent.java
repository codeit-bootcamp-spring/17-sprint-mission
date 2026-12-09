package com.sprint.mission.discodeit.entity;

import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

@Getter
public class BinaryContent {
    private final UUID id;
    private UUID userId;
    private UUID meesageId;
    private final Instant createdAt;


    public BinaryContent(){
        this.id = UUID.randomUUID();

        this.createdAt = Instant.now();


    }


}
