package com.sprint.mission.discodeit.service.file;

import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.service.UserService;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;
import java.util.UUID;


public class FileUserService implements UserService {
    //저장 파일 위치 : 프로젝트 폴더 아래 file-data/user.ser
    private final Path filePath = Path.of("file-data", "users.ser");

    //저장 로직
    //파일 전체를 읽어 map으로 반환. 파일이 없으면 빈 map
    @SuppressWarnings("unchecked")
    private Map<UUID, User> load() {
        if (!Files.exists(filePath)) {
            return new HashMap<>();
        }
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(filePath.toFile()))) {
            return (Map<UUID, User>) in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException("파일을 읽지 못헸습니다: " + filePath, e);
        }
    }
    //Map 전체를 파일에 덮어씀
    private void save(Map<UUID, User> data) {
        try {
            Files.createDirectories(filePath.getParent());
            try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream((filePath.toFile())))) {
                out.writeObject(data);
            }
        } catch (IOException e) {
                throw new RuntimeException("파일 쓰지 못했습니다: " + filePath, e);
        }
    }
    //비즈니스 모델
    //생성
    @Override
    public User create(String username, String email, String password) {
        Map<UUID, User> data = load();
        User user = new User(username, email, password);
        data.put(user.getId(), user);
        save(data);
        return user;
    }
    //조회
    @Override
    public User find(UUID userId) {
        User user = load().get(userId);
         if(user == null) {
            throw new IllegalArgumentException("사용자를 찾을 수 없습니다. id= " + userId);
        }
        return user;
    }
    @Override
    public List<User> findAll() {
       return new ArrayList<>(load().values());
    }
    //업데이트
    @Override
    public User update(UUID userId, String username, String email, String password) {
        Map<UUID, User> data = load();
        User user = data.get(userId);
        if (user == null) {
            throw new IllegalArgumentException("사용자를 찾을 수 없습니다. id= " + userId);
        }
        user.update(username, email, password);
        save(data);
        return user;
    }
    //삭제
    @Override
    public void delete(UUID userId) {
        Map<UUID, User> data = load();
        if (data.remove(userId) == null) {
            throw new IllegalArgumentException("사용자를 찾을 수 없습니다. id= " + userId);
        }
        save(data);
    }
}
