package com.sprint.mission.discodeit.entity;

import lombok.Getter;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

@Getter
public class BinaryContent implements Serializable {
    private static final long serialVersionUID = 1L;
    private final UUID id;
    private UUID userId;
    private UUID meesageId;
    private final String fileName;
    private final String contentType;
    private byte[] bytes;
    private final Instant createdAt;


    public BinaryContent(String fileName,String contentType, byte[] bytes){
        this.id = UUID.randomUUID();
        this.fileName = fileName;
        this.contentType = contentType;
        this.bytes = bytes;

        this.createdAt = Instant.now();


    }

    @Override
    public String toString(){
        return "BinaryContent { 유저 ID : " + userId + ", " + "메시지 ID : " + meesageId + ", " + "생성된 시간 : " + createdAt + "}";
    }


}
