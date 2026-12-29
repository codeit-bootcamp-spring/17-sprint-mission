package com.sprint.mission.discodeit.service;

import com.sprint.mission.discodeit.dto.UserStatusCreateRequest;
import com.sprint.mission.discodeit.dto.UserStatusUpdateRequest;
import com.sprint.mission.discodeit.entity.UserStatus;

import java.util.List;
import java.util.UUID;

public interface UserStatusService {
    UserStatus create(UserStatusCreateRequest req);
    UserStatus find(UUID id);
    UserStatus findByUserId(UUID userId);
    List<UserStatus> findAll();
    void update(UserStatusUpdateRequest req, UUID statusId);
    void updateByUserId(UserStatusUpdateRequest req, UUID userId);
    void delete(UUID id);
}
