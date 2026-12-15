package com.sprint.mission.discodeit.entity;

import lombok.Getter;

import java.io.Serializable;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Getter
public class BinaryContent implements Serializable {

    private static final long serialVersionUID = 1L;

    /*
    이미지, 파일 등 바이너리 데이터를 표현
    사용자의 프로필 이미지, 메시지에 첨부된 파일을 저장
    */

    // 도메인 공통 필드
    private final UUID id;
    private final Instant createdAt;

    String fileName;
    String contentType;
    byte[] bytes;


    public BinaryContent(String fileName, String contentType, byte[] bytes){
        id = UUID.randomUUID();
        this.createdAt = Instant.now();
        this.fileName = fileName;
        this.contentType = contentType;
        this.bytes = bytes;
    }

}
