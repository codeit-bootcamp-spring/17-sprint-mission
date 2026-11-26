package com.sprint.mission.discodeit.service.file;

import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.service.UserService;
import com.sprint.mission.discodeit.util.FileIoHelper;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

public class FileUserService implements UserService{
    private final Path directory;

    public FileUserService()
    {
        this.directory = Paths.get(System.getProperty("user.dir"), "data", "users");
        FileIoHelper.init(directory);
    }

    private Path getFilePath(UUID userId)
    {
        return directory.resolve(userId + ".ser");
    }

    @Override
    public User create(String userName)
    {
        User user = new User(userName);

        FileIoHelper.save(getFilePath(user.getUserId()), user);

        return user;
    }

    @Override
    public User findById(UUID userId)
    {

    }

    @Override
    public List<User> findByAll()
    {
        throw new NoSuchElementException();
    }

    @Override
    public User update(UUID userId, String userName)
    {
        throw new NoSuchElementException();
    }

    @Override
    public void delete(UUID userId)
    {
        throw new NoSuchElementException();
    }

}
