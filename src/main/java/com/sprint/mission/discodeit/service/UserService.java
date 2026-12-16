package com.sprint.mission.discodeit.service;

import com.sprint.mission.discodeit.dto.BinaryContentCreateRequest;
import com.sprint.mission.discodeit.dto.UserCreateRequest;
import com.sprint.mission.discodeit.dto.UserDto;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserService {

    UserDto create(UserCreateRequest request, Optional<BinaryContentCreateRequest> profile);
    UserDto find(UUID id);
    List<UserDto> findAll();
    UserDto update(UUID id, UserCreateRequest request, Optional<BinaryContentCreateRequest> profile);
    void delete(UUID id);
}
