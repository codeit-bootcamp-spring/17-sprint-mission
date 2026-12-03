package com.sprint.mission.discodeit.service;

import com.sprint.mission.discodeit.entity.User;

import java.io.FileNotFoundException;
import java.util.List;
import java.util.UUID;

public interface UserService {
    User create(String username, String email, String password) throws FileNotFoundException;
    User find(UUID userId);
    List<User> findAll();
    User update(UUID userId, String username, String email, String password);
    void delete(UUID userId);
}
