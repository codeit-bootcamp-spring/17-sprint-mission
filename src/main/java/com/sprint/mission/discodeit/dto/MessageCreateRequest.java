package com.sprint.mission.discodeit.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

@Schema(description = "Message 생성 정보")
public record MessageCreateRequest(

        @NotEmpty
        String content,

        @NotNull
        UUID channelId,

        @NotNull
        UUID authorId
) {
}
