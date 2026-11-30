package com.sprint.mission.discodeit.repository.file;

import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.repository.MessageRepository;
import com.sprint.mission.discodeit.util.FileUtils;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

public class FileMessageRepository implements MessageRepository {
    // 메시지 객체를 저장할 디렉터리 경로
    private final Path path;

    public FileMessageRepository() {
        this.path = Paths.get(
                System.getProperty("user.dir"),
                "file-data",
                "messages.ser"
        );
    }

    @Override
    public boolean exists(UUID messageId) {
        Map<UUID, Message> data = FileUtils.load(path);
        return data.containsKey(messageId);
    }

    @Override
    public Optional<Message> find(UUID messageId) {
        Map<UUID, Message> data = FileUtils.load(path);
        return Optional.ofNullable(data.get(messageId));
    }

    @Override
    public List<Message> findAll() {
        Map<UUID, Message> data = FileUtils.load(path);
        return new ArrayList<>(data.values());
    }

    @Override
    public Message save(Message message) {
        Map<UUID, Message> data = FileUtils.load(path);
        data.put(message.getId(), message);
        FileUtils.save(path, data);
        return message;
    }

    @Override
    public void delete(UUID messageId) {
        Map<UUID, Message> data = FileUtils.load(path);
        data.remove(messageId);
        FileUtils.save(path, data);
    }
}
