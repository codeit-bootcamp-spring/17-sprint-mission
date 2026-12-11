package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.service.UserService;
import com.sprint.mission.discodeit.repository.UserRepository;

import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class BasicUserService implements UserService {

    private final UserRepository userRepository;

    public BasicUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }
    //생성
    @Override
    public User create(String username, String email, String password) {
        User user = new User(username, email, password);

        return userRepository.save(user);
    }
    //조회
    @Override
    public User find(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다. id=" + userId));
    }
    @Override
    public List<User> findAll() {
        return userRepository.findAll();
    }
    //업데이트
    @Override
    public User update(UUID userId, String username, String email, String password) {
        User user = find(userId);
        user.update(username,email,password);
        return userRepository.save(user);
    }
    //삭제
    @Override
    public void delete(UUID userId) {
        if(!userRepository.existsById(userId)) {
            throw new IllegalArgumentException("사용자를 찾을 수 없습니다. id=" + userId);
        }
        userRepository.deleteById(userId);
    }
}
