package com.sprint.mission.discodeit.service.file;

import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.service.UserService;
import com.sprint.mission.discodeit.util.FileIoHelper;
import com.sprint.mission.discodeit.util.FileRepository;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

public class FileUserService implements UserService{
    private final FileRepository<User> repository;

    public FileUserService()
    {
        /*this.directory = Paths.get(System.getProperty("user.dir"), "data", "users");
        FileIoHelper.init(directory);*/

        this.repository = new FileRepository<User>(Paths.get(System.getProperty("user.dir"), "data", "users"));
    }

   /* private Path getFilePath(UUID userId)
    {
        return directory.resolve(userId + ".ser");
    }*/

    @Override
    public User create(String userName)
    {
        User user = new User(userName);

        repository.save(user.getUserId(), user);

        return user;
    }

    @Override
    public User findById(UUID userId)
    {
        if (!repository.isExists(userId))
            throw new NoSuchElementException("사용자를 찾을 수 없습니다." + userId);

        return repository.findById(userId);
    }

    @Override
    public List<User> findByAll()
    {
        return repository.findAll();
    }

    @Override
    public User update(UUID userId, String userName)
    {
        User user = findById(userId);

        user.update(userName);

        repository.save(userId, user);

        return user;
    }

    @Override
    public void delete(UUID userId)
    {
        findById(userId);

        repository.delete(userId);
    }

}
