package com.sprint.mission.discodeit.repository;

import com.sprint.mission.discodeit.entity.Message;

import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

public interface MessageRepository {

    <T> void save(Path filePath, T data);
    Message save(Message message);
    Message findById(UUID messageId);
    List<Message> findAll();
    boolean existsById(UUID messageId);
    void deleteById(UUID messageId);
}
