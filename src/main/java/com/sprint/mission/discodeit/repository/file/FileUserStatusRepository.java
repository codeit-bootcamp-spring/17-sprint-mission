package com.sprint.mission.discodeit.repository.file;

import com.sprint.mission.discodeit.entity.UserStatus;
import com.sprint.mission.discodeit.repository.UserStatusRepository;
import org.springframework.stereotype.Repository;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

@Repository
public class FileUserStatusRepository implements UserStatusRepository {

    Path DIRECTORY;
    private final Path filePath = Path.of("file-data", "user-statuses.ser");

    FileUserStatusRepository(){
        this.DIRECTORY = Paths.get(System.getProperty("user.dir"),
                "file-data", UserStatus.class.getSimpleName());
    }

    @SuppressWarnings("unchecked")
    public Map<UUID, UserStatus> load() {
        if (!Files.exists(filePath)) {
            return new HashMap<>();
        }
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(filePath.toFile()))) {
            return (Map<UUID, UserStatus>) in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException("파일을 읽지 못했습니다: " + filePath, e);
        }
    }

    // 기존 FileUserService의 save()에서 옮겨와 이름 변경
    // 사용자 Map 전체를 파일에 기록
    public void write(Map<UUID, UserStatus> data) {
        try {
            Files.createDirectories(filePath.getParent());   // file-data 폴더가 없으면 만듭니다.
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
    public Optional<UserStatus> findById(UUID userStatusId) {
        UserStatus userStatus = load().get(userStatusId);
        return Optional.ofNullable(userStatus);
    }

    @Override
    public List<UserStatus> findAll() {
        return load().values().stream().toList();
    }

    @Override
    public boolean existsById(UUID userStatusId) {
        return load().containsKey(userStatusId);
    }

    @Override
    public UserStatus deleteById(UUID userStatusId) {
        Map<UUID, UserStatus> data = load();
        UserStatus userStatus = data.remove(userStatusId);
        write(data);
        return userStatus;
    }

    @Override
    public Optional<UserStatus> findByUserId(UUID userId) {
        return findAll().stream()
                .filter(userStatus -> userStatus.getUserId().equals(userId))
                .findFirst();
    }

    @Override
    public void deleteByUserId(UUID userId) {
        findByUserId(userId).ifPresent(userStatus -> deleteById(userStatus.getId()));

    }
}
