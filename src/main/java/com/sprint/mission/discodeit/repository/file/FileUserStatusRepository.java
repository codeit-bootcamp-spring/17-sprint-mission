package com.sprint.mission.discodeit.repository.file;

import com.sprint.mission.discodeit.entity.UserStatus;
import com.sprint.mission.discodeit.repository.UserStatusRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Repository
@ConditionalOnProperty(
        prefix = "discodeit.repository",
        name = "type",
        havingValue = "file"
)
public class FileUserStatusRepository implements UserStatusRepository {

    private final Path directory;
    private final Path filePath;

    public FileUserStatusRepository(
            @Value("${discodeit.repository.file-directory:.discodeit}") String fileDirectory
    ) {
        this.directory = Paths.get(
                System.getProperty("user.dir"),
                fileDirectory,
                UserStatus.class.getSimpleName()
        );
        this.filePath = this.directory.resolve("user-statuses.ser");
        try {
            Files.createDirectories(this.directory);
        } catch (IOException e) {
            throw new RuntimeException("디렉토리를 생성하지 못했습니다: " + this.directory, e);
        }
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
            Files.createDirectories(directory);
            try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(filePath.toFile()))) {
                out.writeObject(data);
            }
        } catch (IOException e) {
            throw new RuntimeException("파일에 쓰지 못했습니다: " + filePath, e);
        }
    }

    @Override
    public UserStatus save(UserStatus userStatus) {
        Map<UUID, UserStatus> data = load();
        data.put(userStatus.getId(), userStatus);
        write(data);
        return userStatus;
    }

    @Override
    public Optional<UserStatus> findById(UUID id) {
        return Optional.ofNullable(load().get(id));
    }

    @Override
    public List<UserStatus> findAll() {
        return new ArrayList<>(load().values());
    }

    @Override
    public boolean existsById(UUID id) {
        return load().containsKey(id);
    }

    @Override
    public void deleteById(UUID id) {
        Map<UUID, UserStatus> data = load();
        data.remove(id);
        write(data);
    }

    @Override
    public Optional<UserStatus> findByUserId(UUID userId) {
        return findAll().stream()
                .filter(status -> userId != null && userId.equals(status.getUserId()))
                .findFirst();
    }

    @Override
    public void deleteByUserId(UUID userId) {
        findByUserId(userId).ifPresent(status -> deleteById(status.getId()));
    }
}