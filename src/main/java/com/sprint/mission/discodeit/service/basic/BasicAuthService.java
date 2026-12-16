package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.dto.LoginRequest;
import com.sprint.mission.discodeit.dto.UserDto;
import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.service.AuthService;
import com.sprint.mission.discodeit.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.NoSuchElementException;
import java.util.Optional;

@RequiredArgsConstructor
@Service
public class BasicAuthService implements AuthService {
   private final UserRepository userRepository;
    @Override
    public User login(LoginRequest loginRequest){
        User user = userRepository.findByUsername(loginRequest.username()).orElseThrow(() -> new NoSuchElementException("존재하지않는 닉네임 입니다." + loginRequest.username()));
        if(user.getPassword().equals(loginRequest.password())){
            return user;
        }
        throw new IllegalArgumentException("비밀번호가 일치하지 않습니다.");
    }
}
