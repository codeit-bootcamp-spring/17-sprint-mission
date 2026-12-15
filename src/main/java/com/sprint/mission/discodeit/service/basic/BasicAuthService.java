package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.dto.LoginRequest;
import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.service.AuthService;
import org.springframework.stereotype.Service;

import java.util.NoSuchElementException;
import java.util.Optional;

@Service
public class BasicAuthService implements AuthService {

    UserRepository userRepository;

    @Override
    public Optional<User> login(LoginRequest request) {

        Optional<User> user = userRepository.findByUserName(request.userName());
        if (user.isEmpty()){
            throw new NoSuchElementException("사용자를 찾을 수 없습니다. userName=" + request.userName());
        }
        // 비밀번호가 일치한다면 사용자 정보 반환
        if (user.get().getPassword().equals(request.password())){
            return user;
        }
        else{
            throw new NoSuchElementException("비밀번호가 일치하지 않습니다.");
        }
    }
}
