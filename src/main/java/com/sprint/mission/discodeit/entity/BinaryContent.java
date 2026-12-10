package com.sprint.mission.discodeit.entity;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

public class BinaryContent implements Serializable {
    private static final long serialVersion = 1L;
    private final String fileName;
    private final String contentType;
    private final byte[] bytes;
    private final Instant createdAt = Instant.now();

    public BinaryContent(String fileName,String contentType,byte[] bytes){
        this.fileName = fileName;
        this.contentType = contentType;
        this.bytes = bytes;
    }

}
