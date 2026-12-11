package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.dto.UserDto;
import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BasicUserService implements UserService {
    private final UserRepository userRepository;

    @Override
    public UserDto create(String username, String email, String password){
        UserDto userdto = new userdto(username, email, password, null);
        return userRepository.save(UserDto);
    }

    @Override
    public  UserDto find(UUID userId){
        return userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다. id=" + userId));
    }

    @Override
    public List<UserDto> findAll(){
        return userRepository.findAll();
    }

    @Override
    public UserDto update(UUID userId, String username, String email, String password){
        UserDto userdto = find(userId);
        UserDto.update(username, email, password);
        return userRepository.save(UserDto);
    }

    @Override
    public void delete(UUID userId){
        if (!userRepository.existsById(userId)){
            throw new IllegalArgumentException("사용자를 찾을 수 없습니다. id=" + userId);
        }
        userRepository.deleteById(userId);
    }
}
