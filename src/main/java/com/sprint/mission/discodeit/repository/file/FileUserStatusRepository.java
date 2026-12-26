package com.sprint.mission.discodeit.repository.file;

import com.sprint.mission.discodeit.entity.UserStatus;
import com.sprint.mission.discodeit.repository.UserStatusRepository;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import org.springframework.stereotype.Repository;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.beans.factory.annotation.Value;
@Repository
@ConditionalOnProperty(
        prefix = "discodeit.repository",
        name = "type",
        havingValue = "file"
)
public class FileUserStatusRepository implements UserStatusRepository{

    private final Path filePath;

    public FileUserStatusRepository(
            @Value("${discodeit.repository.file-directory:.discodeit}") String fileDirectory
    ) {
        this.filePath = Path.of(
                System.getProperty("user.dir"),
                fileDirectory,
                UserStatus.class.getSimpleName(),
                "user-statuses.ser"
        );
    }

    @SuppressWarnings("unchecked")
    private Map<UUID, UserStatus> load() {
        if (!Files.exists(filePath)) {
            return new HashMap<>();
        }

        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(filePath.toFile()))) {
            return (Map<UUID, UserStatus>) in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException("파일을 읽지 못했습니다: " + filePath, e);
        }
    }

    private void write(Map<UUID, UserStatus> data) {
        try {
            Files.createDirectories(filePath.getParent());

            try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(filePath.toFile()))) {
                out.writeObject(data);
            }
        } catch (IOException e) {
            throw new RuntimeException("파일에 쓰지 못했습니다: " + filePath, e);
        }
    }

    @Override
    public synchronized UserStatus save(UserStatus userStatus) {
        Map<UUID, UserStatus> data  = load();

        data.put(userStatus.getId(), userStatus);
        write(data);

        return userStatus;
    }

    @Override
    public synchronized Optional<UserStatus> findById(UUID id) {
        return Optional.ofNullable(load().get(id));
    }

    @Override
    public synchronized List<UserStatus> findAll() {
        return new ArrayList<>(load().values());
    }

    @Override
    public synchronized boolean existsById(UUID id) {
        return load().containsKey(id);
    }

    @Override
    public synchronized void deleteById(UUID id) {
        Map<UUID, UserStatus> data = load();

        data.remove(id);
        write(data);
    }

    @Override
    public synchronized Optional<UserStatus> findByUserId(UUID userId) {
        return findAll().stream()
                .filter(userStatus -> userStatus.getUserId().equals(userId))
                .findFirst();
    }

    @Override
    public synchronized void deleteByUserId(UUID userId) {
        findByUserId(userId).ifPresent(userStatus -> deleteById(userStatus.getId()));
    }
}
