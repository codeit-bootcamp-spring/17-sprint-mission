package com.sprint.mission.discodeit.repository;

import com.sprint.mission.discodeit.status.UserStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserStatusRepository {

    UserStatus save(UserStatus readStatus);

    Optional<UserStatus> findById(UUID id);

    Optional<UserStatus> findByUserId(UUID userId);

    List<UserStatus> findAll();

    void delete(UUID id);

    void deleteByUserId(UUID userId);
}
