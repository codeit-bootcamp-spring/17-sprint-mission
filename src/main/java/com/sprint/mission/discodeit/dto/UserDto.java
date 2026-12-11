package com.sprint.mission.discodeit.dto;

import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.entity.UserStatus;

import java.time.Instant;
import java.util.UUID;

public record UserDto(UUID id, Instant createdAt, Instant updatedAt, String username, String email, UUID profileId, boolean online) {
    public static UserDto of(User user, UserStatus status){
        return new UserDto(user.getId(),user.getCreatedAt(),user.getUpdatedAt(),user.getName(),user.getEmail(),user.getProfileId(), status.isLoggedIn());
    }
}
