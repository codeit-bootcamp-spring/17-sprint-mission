package com.sprint.mission.discodeit.service.file;

import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.repository.file.FileUserRepository;
import com.sprint.mission.discodeit.service.UserService;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

public class FileUserService implements UserService{

    FileUserRepository fileUserRepository = new FileUserRepository();

    // 비즈니스 로직
    @Override
    public User create(String userName, String email, String password) {
        User user = new User(userName, email, password);
        return fileUserRepository.save(user);
    }

    @Override
    public User find(UUID userId) {
        return fileUserRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다. id=" + userId));
    }

    @Override
    public List<User> findAll() {
        return new ArrayList<>(fileUserRepository.load().values());
    }

    @Override
    public User update(UUID userId, String userName, String email, String password) {
        User user = find(userId);
        if (user == null){
            throw new IllegalArgumentException("사용자를 찾을 수 없습니다. id=" + userId);
        }
        user.update(userName, email, password);
        fileUserRepository.save(user);

        return user;
    }

    @Override
    public void delete(UUID userId) {
            if (!fileUserRepository.existsById(userId)){
                throw new IllegalArgumentException("사용자 삭제 실패: id=" + userId);
            }
        fileUserRepository.deleteById(userId);
    }
}
