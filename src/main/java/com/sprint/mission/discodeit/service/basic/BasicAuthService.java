package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.dto.LoginRequest;
import com.sprint.mission.discodeit.dto.UserDto;
import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.service.AuthService;
import com.sprint.mission.discodeit.service.UserService;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BasicAuthService implements AuthService {

  private final UserRepository userRepository;
  private final UserService userService;

  @Override
  public UserDto login(LoginRequest request) {

    Optional<User> user = userRepository.findByUsername(request.username());
    if (user.isEmpty()) {
      throw new IllegalArgumentException("사용자를 찾을 수 없습니다.");
    }
    // 비밀번호가 일치한다면 사용자 정보 반환
    if (user.get().getPassword().equals(request.password())) {
      return userService.toDto(user.get());
    } else {
      // 보안을 위해 비밀번호 불일치를 알리지 않음
      throw new IllegalArgumentException("사용자를 찾을 수 없습니다.");
    }
  }
}
