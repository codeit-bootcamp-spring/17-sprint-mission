package com.sprint.mission.discodeit.repository.file;

import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.repository.MessageRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

import java.io.*;
import java.nio.file.Path;
import java.util.*;
@Repository
@ConditionalOnProperty(name= "discodeit.repository.type",
        havingValue = "file")
public class FileMessageRepository
        extends AbstractFileRepository<Message> implements MessageRepository {

    public FileMessageRepository(@Value("${discodeit.repository.file-directory:.discodeit}") String fileDirectory) {
        super(Path.of(fileDirectory, "message.ser"));
    }

    @Override
    public Message save(Message message) {
        Map<UUID, Message> data = load();
        data.put(message.getId(), message);
        write(data);
        return message;
    }
    @Override
    public Optional<Message> findById(UUID id) {
        return Optional.ofNullable(load().get(id));
    }
    @Override
    public List<Message> findAll() {
        return new ArrayList<>(load().values());
    }
    @Override
    public boolean existsById(UUID id) {
        return load().containsKey(id);
    }
    @Override
    public void deleteById(UUID id) {
        Map<UUID, Message> data = load();
        data.remove(id);
        write(data);
    }
    @Override
    public List<Message> findAllByChannelId(UUID channelId) {
        return findAll().stream()
                .filter(message -> message.getChannelId().equals(channelId))
                .toList();
    }
    @Override
    public void deleteAllByChannelId(UUID channelId) {
        findAllByChannelId(channelId).forEach(message -> deleteById(message.getId()));
    }

}



