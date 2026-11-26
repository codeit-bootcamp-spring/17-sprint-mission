package com.sprint.mission.discodeit.service.jcf;

import com.sprint.mission.discodeit.service.UserService;
import com.sprint.mission.discodeit.entity.User;

import java.util.*;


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
    public User findById(UUID userId)
    {
        User user =  data.get(userId);

        if (user != null)
            return user;

        throw new NoSuchElementException("사용자를 찾을 수 없습니다" + userId);
    }

    @Override
    public List<User> findByAll()
    {
        return new ArrayList<>(data.values());
    }

    @Override
    public User update(UUID userId, String userName)
    {
        User user =  findById(userId);

        user.update(userName);

        return user;
    }

    @Override
    public void delete(UUID userId)
    {
        findById(userId);
        data.remove(userId);
    }
}
