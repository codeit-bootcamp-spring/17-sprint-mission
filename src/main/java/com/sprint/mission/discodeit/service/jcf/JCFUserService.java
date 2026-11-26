package com.sprint.mission.discodeit.service.jcf;

import com.sprint.mission.discodeit.service.UserService;
import com.sprint.mission.discodeit.entity.User;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;


public class JCFUserService implements UserService {

    private final Map<UUID, User> data;

    public JCFUserService()
    {
        this.data = new HashMap<>();
    }

    @Override
    public User create(String userName)
    {
        User user = new User(userName);

        data.put(user.getUserId(), user);

        return user;
    }

    @Override
    public User findById()
    {
        throw new RuntimeException();
    }

    @Override
    public List<User> findByAll()
    {
        throw new RuntimeException();
    }

    @Override
    public User update()
    {
        throw new RuntimeException();
    }

    @Override
    public void delete()
    {

    }
}
