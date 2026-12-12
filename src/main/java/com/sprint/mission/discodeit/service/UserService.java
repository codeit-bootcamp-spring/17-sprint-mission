package com.sprint.mission.discodeit.service;

import com.sprint.mission.discodeit.dto.BinaryContentCreateRequest;
import com.sprint.mission.discodeit.dto.UserCreateRequest;
import com.sprint.mission.discodeit.dto.UserDto;
import com.sprint.mission.discodeit.dto.UserUpdateRequest;

import java.util.List;
import java.util.UUID;
import java.util.Optional;

public interface UserService {
    //생성 c
    UserDto create(UserCreateRequest request, Optional<BinaryContentCreateRequest> profile);
    //단건 조회 r
    UserDto find(UUID userId);
    //전체 조회 r
    List<UserDto> findAll();
    //업데이트 u
    UserDto update(UUID userId, UserUpdateRequest request, Optional<BinaryContentCreateRequest> profile);
    //삭제 d
    void delete(UUID userId);
}
