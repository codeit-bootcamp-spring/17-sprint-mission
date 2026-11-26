package com.sprint.mission.discodeit.service;

import com.sprint.mission.discodeit.entity.User;
import java.util.List;

public interface UserService {
    User create(String userName);

    User findById();

    List<User> findByAll();

    User update();

    void delete();
}
