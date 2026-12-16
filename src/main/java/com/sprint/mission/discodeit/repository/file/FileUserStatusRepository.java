package com.sprint.mission.discodeit.repository.file;

import com.sprint.mission.discodeit.entity.UserStatus;
import com.sprint.mission.discodeit.repository.UserStatusRepository;
import org.springframework.stereotype.Repository;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

@Repository
public class FileUserStatusRepository implements UserStatusRepository {
    private final Path filePath = Path.of("file-data", "user-statuses.ser");

    private Map<UUID, UserStatus> load() {
        if (!Files.exists(filePath)) {
            return new HashMap<>();
        }

        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(filePath.toFile()))) {
            if (!(in.readObject() instanceof Map<?, ?> rawMap)) {
                throw new IllegalStateException("잘못된 파일 형식입니다.");
            }
            return rawMap.entrySet().stream()
                    .filter(e -> e.getKey() instanceof UUID && e.getValue() instanceof UserStatus)
                    .collect(Collectors.toMap(e -> (UUID) e.getKey(), e -> (UserStatus) e.getValue()));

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
    public Optional<UserStatus> findByUserId(UUID userId) {
        return load().values().stream()
                .filter(us -> us.getUserId().equals(userId))
                .findFirst();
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
    public void deleteByUserId(UUID userId) {
        Map<UUID, UserStatus> data = load();
        data.values().removeIf(us -> us.getUserId().equals(userId));
        write(data);
    }
}