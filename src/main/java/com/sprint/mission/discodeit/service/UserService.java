package com.sprint.mission.discodeit.service;

import com.sprint.mission.discodeit.dto.BinaryContentCreateRequest;
import com.sprint.mission.discodeit.dto.UserCreateRequest;
import com.sprint.mission.discodeit.dto.UserDto;
import com.sprint.mission.discodeit.dto.UserUpdateRequest;
import com.sprint.mission.discodeit.entity.BinaryContent;
import com.sprint.mission.discodeit.entity.User;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserService {
    UserDto create(UserCreateRequest request);

    UserDto create(UserCreateRequest request, Optional<BinaryContentCreateRequest> profile);

    UserDto find(UUID userId);

    List<UserDto> findByAll();

    UserDto update(UUID userId, UserUpdateRequest request, Optional<BinaryContentCreateRequest> profile);

    void delete(UUID userId);
}
