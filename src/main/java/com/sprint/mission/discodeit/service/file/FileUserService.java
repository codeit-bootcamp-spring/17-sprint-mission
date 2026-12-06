package com.sprint.mission.discodeit.service.file;

import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.service.UserService;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class FileUserService implements UserService {
    // 저장할 파일 위치: 프로젝트 폴더 아래 file-data/users.ser
    private final Path filePath = Path.of("file-data", "users.ser");

    // ---------- 저장 로직 ----------
    // 파일 전체를 읽어 Map으로 돌려줍니다. 파일이 없으면 빈 Map입니다.
    @SuppressWarnings("unchecked")
    private Map<UUID, User> load() {
        if (!Files.exists(filePath)) {
            return new HashMap<>();
        }
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(filePath.toFile()))) {
            return (Map<UUID, User>) in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException("파일을 읽지 못했습니다: " + filePath, e);
        }
    }

    // Map 전체를 파일에 덮어씁니다.
    private void save(Map<UUID, User> data) {
        try {
            Files.createDirectories(filePath.getParent());   // file-data 폴더가 없으면 만듭니다.
            try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(filePath.toFile()))) {
                out.writeObject(data);
            }
        } catch (IOException e) {
            throw new RuntimeException("파일에 쓰지 못했습니다: " + filePath, e);
        }
    }

    // ---------- 비즈니스 로직 ----------
    @Override
    public User create(String username, String email, String password) {
        Map<UUID, User> data = load();
        User user = new User(username, email, password);
        data.put(user.getId(), user);
        save(data);
        return user;
    }

    @Override
    public User find(UUID userId) {
        User user = load().get(userId);
        if (user == null) {
            throw new IllegalArgumentException("사용자를 찾을 수 없습니다. id=" + userId);
        }
        return user;
    }

    @Override
    public List<User> findAll() {
        return new ArrayList<>(load().values());
    }

    @Override
    public User update(UUID userId, String username, String email, String password) {
        Map<UUID, User> data = load();
        User user = data.get(userId);
        if (user == null) {
            throw new IllegalArgumentException("사용자를 찾을 수 없습니다. id=" + userId);
        }
        user.update(username, email, password);
        save(data);   // 바꾼 객체를 다시 저장해야 파일에 반영됩니다.
        return user;
    }

    @Override
    public void delete(UUID userId) {
        Map<UUID, User> data = load();
        if (data.remove(userId) == null) {
            throw new IllegalArgumentException("사용자를 찾을 수 없습니다. id=" + userId);
        }
        save(data);
    }
}