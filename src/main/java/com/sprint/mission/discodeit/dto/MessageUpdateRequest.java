package com.sprint.mission.discodeit.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;

@Schema(description = "수정할 Message 내용")
public record MessageUpdateRequest(

        // 단일 필드인 updateRequest는 null 허용하지 않음
        @NotEmpty
        String newContent
) {
}
