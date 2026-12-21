package com.sprint.mission.discodeit.repository.file;

import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.repository.ChannelRepository;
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
public class FileChannelRepository implements ChannelRepository {

  private final Path DIRECTORY;
  private final String EXTENSION = ".ser";
  private final FileLockProvider fileLockProvider;

  public FileChannelRepository(
      @Value("${discodeit.repository.file-directory:file-data}") String fileDirectory,
      FileLockProvider fileLockProvider) {
    this.DIRECTORY =
        Paths.get(System.getProperty("user.dir"), fileDirectory, Channel.class.getSimpleName());
    this.fileLockProvider = fileLockProvider;
  }

  @SuppressWarnings("unchecked")
  public Map<UUID, Channel> load() {
    Path filePath = DIRECTORY.resolve("channels" + EXTENSION);

    ReentrantLock lock = fileLockProvider.getLock(filePath);
    lock.lock();

    try {
      if (!Files.exists(filePath)) {
        return new HashMap<>();
      }

      try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(filePath.toFile()))) {
        return (Map<UUID, Channel>) in.readObject();
      } catch (IOException | ClassNotFoundException e) {
        throw new RuntimeException("파일을 읽지 못했습니다: " + filePath, e);
      }
    } finally {
      lock.unlock();
    }
  }

  public void write(Map<UUID, Channel> data) {

    Path filePath = DIRECTORY.resolve("channels" + EXTENSION);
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
  public Channel save(Channel channel) {
    Map<UUID, Channel> data = load();
    data.put(channel.getId(), channel);
    write(data);

    return channel;
  }

  @Override
  public Optional<Channel> findById(UUID channelId) {
    Channel channel = load().get(channelId);
    return Optional.ofNullable(channel);
  }

  @Override
  public List<Channel> findAll() {
    return load().values().stream().toList();
  }

  @Override
  public boolean existsById(UUID channelId) {
    return load().containsKey(channelId);
  }

  @Override
  public Channel deleteById(UUID channelId) {
    Map<UUID, Channel> data = load();
    Channel channel = data.remove(channelId);
    write(data);
    return channel;
  }
}
