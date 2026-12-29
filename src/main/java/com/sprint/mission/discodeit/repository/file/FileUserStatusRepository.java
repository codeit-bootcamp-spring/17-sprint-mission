package com.sprint.mission.discodeit.repository.file;

import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.entity.UserStatus;
import com.sprint.mission.discodeit.repository.UserStatusRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.locks.ReentrantLock;

@ConditionalOnProperty(name = "discodeit.repository.type", havingValue = "file")
@Repository
public class FileUserStatusRepository implements UserStatusRepository {

  private final Path DIRECTORY;
  private final String EXTENSION = ".ser";
  private final FileLockProvider fileLockProvider;

  public FileUserStatusRepository(
      @Value("${discodeit.repository.file-directory:file-data}") String fileDirectory,
      FileLockProvider fileLockProvider) {
    this.DIRECTORY =
        Paths.get(System.getProperty("user.dir"), fileDirectory, UserStatus.class.getSimpleName());
    this.fileLockProvider = fileLockProvider;
  }

  @SuppressWarnings("unchecked")
  public Map<UUID, UserStatus> load() {
    Path filePath = DIRECTORY.resolve("user-statuses" + EXTENSION);

    ReentrantLock lock = fileLockProvider.getLock(filePath);
    lock.lock();

    try {
      if (!Files.exists(filePath)) {
        return new HashMap<>();
      }

      try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(filePath.toFile()))) {
        return (Map<UUID, UserStatus>) in.readObject();
      } catch (IOException | ClassNotFoundException e) {
        throw new RuntimeException("파일을 읽지 못했습니다: " + filePath, e);
      }
    } finally {
      lock.unlock();
    }
  }

  public void write(Map<UUID, UserStatus> data) {

    Path filePath = DIRECTORY.resolve("user-statuses" + EXTENSION);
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
      lock.unlock();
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
