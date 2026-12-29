package com.sprint.mission.discodeit.repository.file;

import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.ReadStatus;
import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.repository.ReadStatusRepository;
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
public class FileReadStatusRepository implements ReadStatusRepository {

  // 사용자가 채널별 마지막으로 메시지를 읽은 시간

  private final Path DIRECTORY;
  private final String EXTENSION = ".ser";
  private final FileLockProvider fileLockProvider;

  public FileReadStatusRepository(
      @Value("${discodeit.repository.file-directory:file-data}") String fileDirectory,
      FileLockProvider fileLockProvider) {
    this.DIRECTORY =
        Paths.get(System.getProperty("user.dir"), fileDirectory, ReadStatus.class.getSimpleName());
    this.fileLockProvider = fileLockProvider;
  }

  @SuppressWarnings("unchecked")
  public Map<UUID, ReadStatus> load() {
    Path filePath = DIRECTORY.resolve("read-statuses" + EXTENSION);

    ReentrantLock lock = fileLockProvider.getLock(filePath);
    lock.lock();

    try {
      if (!Files.exists(filePath)) {
        return new HashMap<>();
      }

      try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(filePath.toFile()))) {
        return (Map<UUID, ReadStatus>) in.readObject();
      } catch (IOException | ClassNotFoundException e) {
        throw new RuntimeException("파일을 읽지 못했습니다: " + filePath, e);
      }
    } finally {
      lock.unlock();
    }
  }

  public void write(Map<UUID, ReadStatus> data) {

    Path filePath = DIRECTORY.resolve("read-statuses" + EXTENSION);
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
  public ReadStatus save(ReadStatus readStatus) {
    Map<UUID, ReadStatus> data = load();
    data.put(readStatus.getId(), readStatus);
    write(data);
    return readStatus;
  }

  @Override
  public Optional<ReadStatus> findById(UUID readStatusId) {
    ReadStatus readStatus = load().get(readStatusId);
    return Optional.ofNullable(readStatus);
  }

  @Override
  public List<ReadStatus> findAll() {
    return load().values().stream().toList();
  }

  @Override
  public List<ReadStatus> findAllByUserId(UUID userId) {
    return findAll().stream().filter(readStatus -> readStatus.getUserId().equals(userId)).toList();
  }

  @Override
  public List<ReadStatus> findAllByChannelId(UUID channelId) {
    return findAll().stream()
        .filter(readStatus -> readStatus.getChannelId().equals(channelId))
        .toList();
  }

  @Override
  public boolean existsById(UUID readStatusId) {
    return load().containsKey(readStatusId);
  }

  @Override
  public ReadStatus deleteById(UUID readStatusId) {
    Map<UUID, ReadStatus> data = load();
    ReadStatus readStatus = data.remove(readStatusId);
    write(data);
    return readStatus;
  }

  @Override
  public void deleteAllByChannelId(UUID channelId) {
    List<ReadStatus> readStatuses = findAllByChannelId(channelId);
    for (ReadStatus readStatus : readStatuses) {
      deleteById(readStatus.getId());
    }
  }
}
