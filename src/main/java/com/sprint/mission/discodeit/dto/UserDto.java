package com.sprint.mission.discodeit.dto;

import java.time.Instant;
import java.util.UUID;

public record UserDto(UUID id, Instant createAt, Instant updateAt,
                      String username, String email, UUID profileId, boolean inline) {
}
