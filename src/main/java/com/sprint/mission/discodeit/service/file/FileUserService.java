package com.sprint.mission.discodeit.service.file;

import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.service.UserService;
import com.sprint.mission.discodeit.util.FileIoHelper;

import java.nio.file.Files;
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
        Path path = getFilePath(userId);

        if (!Files.exists(path))
            throw new NoSuchElementException();

        return  FileIoHelper.loadOne(path);

    }

    @Override
    public List<User> findByAll()
    {
        return FileIoHelper.load(directory);
    }

    @Override
    public User update(UUID userId, String userName)
    {
        User user = findById(userId);

        user.update(userName);

        FileIoHelper.save(getFilePath(userId), user);

        return user;
    }

    @Override
    public void delete(UUID userId)
    {
        findById(userId);

        FileIoHelper.delete(getFilePath(userId));
    }

}
