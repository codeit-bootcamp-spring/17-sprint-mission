package com.sprint.mission.discodeit.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import org.jspecify.annotations.Nullable;

@Schema(description = "수정할 Channel 정보")
public record PublicChannelUpdateRequest(

        @Nullable
        String newName,

        @Nullable
        String newDescription
) {
}
