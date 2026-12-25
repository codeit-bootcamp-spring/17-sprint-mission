package com.sprint.mission.discodeit.repository.file;

import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.repository.UserRepository;
import org.springframework.stereotype.Repository;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

@Repository
public class FileUserRepository implements UserRepository {
    private final Path filePath = Path.of("file-data", "users.ser");

    private Map<UUID, User> load() {
        if(!Files.exists(filePath)){
            return new HashMap<>();
        }

        try(ObjectInputStream in = new ObjectInputStream(new FileInputStream(filePath.toFile()))){
            if (!(in.readObject() instanceof Map<?, ?> rawMap)) {
                throw new IllegalStateException("잘못된 파일 형식입니다.");
            }
            return rawMap.entrySet().stream()
                    .filter(e -> e.getKey() instanceof UUID && e.getValue() instanceof User)
                    .collect(Collectors.toMap(e -> (UUID) e.getKey(), e -> (User) e.getValue()));

        } catch (IOException | ClassNotFoundException e){
            throw new RuntimeException("파일을 읽지 못했습니다: " + filePath, e);
        }
    }

    private void write(Map<UUID, User> data){
        try{
            Files.createDirectories(filePath.getParent());
            try(ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(filePath.toFile()))){
                out.writeObject(data);
            }
        } catch (IOException e){
            throw new RuntimeException("파일에 쓰지 못했습니다: " + filePath, e);
        }
    }

    @Override
    public User save(User user) {
        Map<UUID, User> data = load();
        data.put(user.getId(), user);
        write(data);
        return user;
    }

    @Override
    public Optional<User> findById(UUID id){
        return Optional.ofNullable(load().get(id));
    }

    @Override
    public List<User> findAll(){
        return new ArrayList<>(load().values());
    }

    @Override
    public boolean existsById(UUID id){
        return load().containsKey(id);
    }

    @Override
    public void deleteById(UUID id){
        Map<UUID, User> data = load();
        data.remove(id);
        write(data);
    }

    @Override
    public boolean existsByUsername(String username) {
        return findAll().stream().anyMatch(user -> Objects.equals(user.getUsername(), username));
    }

    @Override
    public boolean existsByEmail(String email) {
        return findAll().stream().anyMatch(user -> Objects.equals(user.getEmail(), email));
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return findAll().stream()
                .filter(user -> Objects.equals(user.getUsername(), username))
                .findFirst();
    }
}
