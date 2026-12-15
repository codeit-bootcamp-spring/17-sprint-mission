package com.sprint.mission.discodeit.service;

import com.sprint.mission.discodeit.dto.UserStatusCreateRequest;
import com.sprint.mission.discodeit.dto.UserStatusUpdateRequest;
import com.sprint.mission.discodeit.entity.UserStatus;

import java.util.List;
import java.util.UUID;

public interface UserStatusService {

    public UserStatus create(UserStatusCreateRequest request);
    public UserStatus find(UUID id);
    public List<UserStatus> findAll();
    public void update(UUID id, UserStatusUpdateRequest request);
    public void updateByUserId(UUID userId);
    public void delete(UUID id);
}
