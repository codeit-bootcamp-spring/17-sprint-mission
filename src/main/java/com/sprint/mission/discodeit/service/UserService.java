package com.sprint.mission.discodeit.service;

import com.sprint.mission.discodeit.entity.User;
import java.util.List;
import java.util.UUID;

public interface UserService {
    User create(String userName);

    User findById(UUID userId);

    List<User> findByAll();

    User update(UUID userId, String userName);

    void delete(UUID userId);
}
