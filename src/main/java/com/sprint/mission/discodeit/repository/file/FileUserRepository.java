package com.sprint.mission.discodeit.repository.file;

import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.util.FileUtils;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

public class FileUserRepository implements UserRepository {
    // 회원 객체를 저장할 디렉터리 경로
    private final Path path;

    public FileUserRepository() {
        this.path = Paths.get(
                System.getProperty("user.dir"),
                "file-data",
                "users.ser"
        );
    }

    @Override
    public boolean exists(UUID userId) {
        Map<UUID, User> data = FileUtils.load(path);
        return data.containsKey(userId);
    }

    @Override
    public Optional<User> find(UUID userId) {
        Map<UUID, User> data = FileUtils.load(path);
        return Optional.ofNullable(data.get(userId));
    }

    @Override
    public List<User> findAll() {
        Map<UUID, User> data = FileUtils.load(path);
        return new ArrayList<>(data.values());
    }

    @Override
    public User save(User user) {
        Map<UUID, User> data = FileUtils.load(path);
        data.put(user.getId(), user);
        FileUtils.save(path, data);
        return user;
    }

    @Override
    public void delete(UUID userId) {
        Map<UUID, User> data = FileUtils.load(path);
        data.remove(userId);
        FileUtils.save(path, data);
    }
}
