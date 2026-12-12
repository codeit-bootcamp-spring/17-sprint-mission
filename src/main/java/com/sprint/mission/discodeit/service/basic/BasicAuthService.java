package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.dto.LoginRequest;
import com.sprint.mission.discodeit.dto.UserDto;
import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class BasicAuthService implements AuthService {
    private final UserRepository userRepository;

    @Override
    public UserDto login(LoginRequest loginRequest){
       User user = userRepository.findByUsername(loginRequest.username())
               .orElseThrow(() -> new NoSuchElementException("사용자를 찾을 수 없습니다. username=" + loginRequest.username()));

       if(!user.getPassword().equals(loginRequest.password())){
           throw new IllegalArgumentException("비밀번호가 일치하지 않습니다.");
       }

       return new UserDto(user.getId(), user.getCreatedAt(), user.getUpdatedAt(),
               user.getUsername(), user.getEmail(), user.getProfileId(), false);
    }
}
