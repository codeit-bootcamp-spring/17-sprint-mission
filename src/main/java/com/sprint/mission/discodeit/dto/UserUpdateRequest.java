package com.sprint.mission.discodeit.dto;

import org.jspecify.annotations.Nullable;

public record UserUpdateRequest(
        @Nullable String newUsername,
        @Nullable String newEmail,
        @Nullable String newPassword
) {
}
