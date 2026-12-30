package com.sprint.mission.discodeit.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import org.jspecify.annotations.Nullable;

@Schema(description = "수정할 User 정보")
public record UserUpdateRequest(

        @Nullable
        String newUsername,

        @Nullable
        @Email
        String newEmail,

        @Nullable
        String newPassword
) {
}
