package com.sprint.mission.discodeit.repository;

import com.sprint.mission.discodeit.entity.User;

import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

public interface UserRepository {

    //<T> void save(Path filePath, T data);
    User save(User user);
    User findById(UUID userId);
    List<User> findAll();
    boolean existsById(UUID userId);
    void deleteById(UUID userId);
}
