package com.sprint.mission.discodeit.service;

import com.sprint.mission.discodeit.dto.BinaryContentRequest;
import com.sprint.mission.discodeit.dto.UserCreateRequest;
import com.sprint.mission.discodeit.dto.UserDto;
import com.sprint.mission.discodeit.dto.UserUpdateRequest;
import com.sprint.mission.discodeit.entity.User;

import java.util.List;
import java.util.UUID;

public interface UserService {
    UserDto create(UserCreateRequest req, BinaryContentRequest profile);
    UserDto find(UUID id);
    List<UserDto> findAll();
    UserDto findByName(String name);
    UserDto update(UUID id, UserUpdateRequest req, BinaryContentRequest profile);
    void delete(UUID id);
}
