package com.sprint.mission.discodeit.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "로그인 정보")
public record LoginRequest(

        @NotBlank
        String username,

        @NotBlank
        String password
) {
}
