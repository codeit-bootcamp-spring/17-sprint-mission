package com.sprint.mission.discodeit.entity;

import com.sprint.mission.discodeit.utils.ValidationUtils;
import lombok.Getter;

import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

@Getter
public class BinaryContent  implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    /// 도메인 공통 필드
    private final UUID id;
    private final Instant createdAt;

    private final String fileName;
    private final String contentType;
    private final byte[] bytes;

    public BinaryContent(String fileName, String contentType, byte[] bytes) {
        ValidationUtils.requireNonBlank(fileName, "fileName");
        ValidationUtils.requireNonBlank(contentType, "contentType");
        ValidationUtils.requireNonEmpty(bytes, "bytes");

        this.id = UUID.randomUUID();
        this.createdAt = Instant.now();

        this.fileName = fileName;
        this.contentType = contentType;
        this.bytes = bytes.clone();
    }

// --- Getter ---
    public byte[] getBytes() {
        return bytes.clone();
    }
}
