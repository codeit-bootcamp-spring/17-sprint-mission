package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.service.UserService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class BasicUserService implements UserService {
    private final UserRepository userRepository;


    public BasicUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }


    @Override
    public User create(String userName) {
        User user = new User(userName);

        userRepository.save(user);

        return user;

    }

    @Override
    public User findById(UUID userId) {
        return userRepository.findById(userId).orElseThrow(() -> new NoSuchElementException("사용자를 찾을 수 없습니다" + userId));
    }

    @Override
    public List<User> findByAll() {
        return userRepository.findAll();

    }

    @Override
    public User update(UUID userId, String userName) {
        User user = findById(userId);

        user.update(userName);

        userRepository.save(user);

        return user;

    }

    @Override
    public void delete(UUID userId) {
        findById(userId);
        userRepository.delete(userId);

    }
}
