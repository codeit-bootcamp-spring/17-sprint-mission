package com.sprint.mission.discodeit.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

@Schema(description = "수정할 읽음 상태 정보")
public record ReadStatusUpdateRequest(

        // 단일 필드인 updateRequest는 null 허용하지 않음
        @NotNull
        Instant newLastReadAt
) {
}
