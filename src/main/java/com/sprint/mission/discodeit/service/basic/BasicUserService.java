package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.service.UserService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
@Service
public class BasicUserService implements UserService {
    private final UserRepository userRepository;
    // 저장은 이곳에

    public BasicUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }
    @Override
    public User create(String username, String email, String password) {
        if (userRepository.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException("이미 사용중인 이메일 입니다: " + email);
        }
        User user = new User(username, email, password);
        return userRepository.save(user);
    }
    @Override
    public User find(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다. id= " + userId));
    }
    @Override
    public List<User> findAll() {
        return userRepository.findAll();
    }
    @Override
    public User update(UUID userId, String username, String email, String password) {
        User user = find(userId);
        user.update(username, email, password);
        return userRepository.save(user);
    }
    @Override
    public void delete(UUID userId) {
        if (!userRepository.existsById(userId)) {
            throw new IllegalArgumentException("사용자를 찾을 수 없습니다. id= " + userId);
        }
        userRepository.deleteById(userId);
    }
}
