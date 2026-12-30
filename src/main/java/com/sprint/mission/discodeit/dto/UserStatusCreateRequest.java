package com.sprint.mission.discodeit.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.UUID;

@Schema(description = "User 온라인 상태 생성 정보")
public record UserStatusCreateRequest(

        @NotNull
        UUID userId,

        @NotNull
        Instant lastActiveAt
) {
}
