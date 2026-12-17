package com.sprint.mission.discodeit.service;

import com.sprint.mission.discodeit.dto.LoginRequest;
import com.sprint.mission.discodeit.dto.UserDto;

import java.util.Optional;

public interface AuthService {

    UserDto login(LoginRequest request);
}
