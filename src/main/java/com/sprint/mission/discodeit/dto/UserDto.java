package com.sprint.mission.discodeit.dto;

import java.time.Instant;
import java.util.UUID;

// 사용자 조회 결과: 비밀번호는 빼고, 온라인 여부를 더합니다.
public record UserDto(UUID id, Instant createdAt, Instant updatedAt,
                      String username, String email, UUID profileId, boolean online) {}