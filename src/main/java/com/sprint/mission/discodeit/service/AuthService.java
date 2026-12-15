package com.sprint.mission.discodeit.service;

import com.sprint.mission.discodeit.dto.LoginRequest;
import com.sprint.mission.discodeit.entity.User;

import java.util.Optional;

public interface AuthService {

    Optional<User> login(LoginRequest request);
}
