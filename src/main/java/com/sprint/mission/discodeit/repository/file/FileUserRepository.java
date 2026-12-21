package com.sprint.mission.discodeit.repository.file;

import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Repository;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.locks.ReentrantLock;

@ConditionalOnProperty(name = "discodeit.repository.type", havingValue = "file")
@Repository
public class FileUserRepository implements UserRepository {

  private final Path DIRECTORY;
  private final String EXTENSION = ".ser";
  private final FileLockProvider fileLockProvider;

  public FileUserRepository(
      @Value("${discodeit.repository.file-directory:file-data}") String fileDirectory,
      FileLockProvider fileLockProvider) {
    this.DIRECTORY =
        Paths.get(System.getProperty("user.dir"), fileDirectory, User.class.getSimpleName());
    this.fileLockProvider = fileLockProvider;
  }

  @SuppressWarnings("unchecked")
  public Map<UUID, User> load() {
    Path filePath = DIRECTORY.resolve("users" + EXTENSION);

    ReentrantLock lock = fileLockProvider.getLock(filePath);
    lock.lock();
    // 파일 존재 여부 확인 중 상태가 바뀔 수 있기에 검사 전 잠금을 획득함
    try {
      if (!Files.exists(filePath)) {
        return new HashMap<>();
      }

      try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(filePath.toFile()))) {
        return (Map<UUID, User>) in.readObject();
      } catch (IOException | ClassNotFoundException e) {
        throw new RuntimeException("파일을 읽지 못했습니다: " + filePath, e);
      }
    } finally {
      lock.unlock();
    }
  }

  public void write(Map<UUID, User> data) {
    Path filePath = DIRECTORY.resolve("users" + EXTENSION);
    ReentrantLock lock = fileLockProvider.getLock(filePath);
    lock.lock();

    try {
      Files.createDirectories(DIRECTORY);

      try (ObjectOutputStream out =
          new ObjectOutputStream(new FileOutputStream(filePath.toFile()))) {
        out.writeObject(data);
      }
    } catch (IOException e) {
      throw new RuntimeException("파일에 쓰지 못했습니다: " + DIRECTORY, e);
    } finally {
      if (lock.isHeldByCurrentThread()) {
        lock.unlock();
      }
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
  public Optional<User> findById(UUID userId) {
    User user = load().get(userId);
    return Optional.ofNullable(user);
  }

  @Override
  public List<User> findAll() {
    return load().values().stream().toList();
  }

  @Override
  public boolean existsById(UUID userId) {
    return load().containsKey(userId);
  }

  @Override
  public User deleteById(UUID userId) {
    Map<UUID, User> data = load();
    User user = data.remove(userId);
    write(data);
    return user;
  }

  @Override
  public Optional<User> findByUserName(String username) {
    return findAll().stream().filter(user -> user.getUsername().equals(username)).findFirst();
  }

  @Override
  public boolean existsByUserName(String username) {
    return findAll().stream().anyMatch(user -> user.getUsername().equals(username));
  }

  @Override
  public Optional<User> findByUserEmail(String email) {
    return findAll().stream().filter(user -> user.getEmail().equals(email)).findFirst();
  }

  @Override
  public boolean existsByEmail(String email) {
    return findAll().stream().anyMatch(user -> user.getEmail().equals(email));
  }
}
