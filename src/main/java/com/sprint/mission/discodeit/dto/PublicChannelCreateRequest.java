package com.sprint.mission.discodeit.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Public Channel 생성 정보")
public record PublicChannelCreateRequest(

        @NotBlank
        String name,

        @NotNull
        String description
) {
}
