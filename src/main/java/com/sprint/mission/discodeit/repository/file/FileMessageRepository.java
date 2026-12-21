package com.sprint.mission.discodeit.repository.file;

import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.entity.ReadStatus;
import com.sprint.mission.discodeit.entity.UserStatus;
import com.sprint.mission.discodeit.repository.MessageRepository;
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
public class FileMessageRepository implements MessageRepository {

  private final Path DIRECTORY;
  private final String EXTENSION = ".ser";
  private final FileLockProvider fileLockProvider;

  public FileMessageRepository(
      @Value("${discodeit.repository.file-directory:file-data}") String fileDirectory,
      FileLockProvider fileLockProvider) {
    this.DIRECTORY =
        Paths.get(System.getProperty("user.dir"), fileDirectory, Message.class.getSimpleName());
    this.fileLockProvider = fileLockProvider;
  }

  @SuppressWarnings("unchecked")
  public Map<UUID, Message> load() {
    Path filePath = DIRECTORY.resolve("messages" + EXTENSION);

    ReentrantLock lock = fileLockProvider.getLock(filePath);
    lock.lock();

    try {
      if (!Files.exists(filePath)) {
        return new HashMap<>();
      }

      try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(filePath.toFile()))) {
        return (Map<UUID, Message>) in.readObject();
      } catch (IOException | ClassNotFoundException e) {
        throw new RuntimeException("파일을 읽지 못했습니다: " + filePath, e);
      }
    } finally {
      lock.unlock();
    }
  }

  public void write(Map<UUID, Message> data) {

    Path filePath = DIRECTORY.resolve("messages" + EXTENSION);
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
  public Message save(Message message) {
    Map<UUID, Message> data = load();
    data.put(message.getId(), message);
    write(data);
    return message;
  }

  @Override
  public Optional<Message> findById(UUID messageId) {
    Message message = load().get(messageId);
    return Optional.ofNullable(message);
  }

  @Override
  public List<Message> findAll() {
    return load().values().stream().toList();
  }

  @Override
  public boolean existsById(UUID messageId) {
    return load().containsKey(messageId);
  }

  @Override
  public Message deleteById(UUID messageId) {
    Map<UUID, Message> data = load();
    Message message = data.remove(messageId);
    write(data);
    return message;
  }

  @Override
  public List<Message> findAllByChannelId(UUID channelId) {
    return findAll().stream().filter(message -> message.getChannelId().equals(channelId)).toList();
  }

  @Override
  public void deleteAllByChannelId(UUID channelId) {
    List<Message> messages = findAllByChannelId(channelId);
    for (Message message : messages) {
      deleteById(message.getId());
    }
  }
}
