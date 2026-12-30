package com.sprint.mission.discodeit.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

@Schema(description = "Binary Content 생성 정보")
public record BinaryContentCreateRequest(

        @NotBlank
        String fileName,

        @NotBlank
        String contentType,

        @NotEmpty
        byte[] bytes
) {
}
