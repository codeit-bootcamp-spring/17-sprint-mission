package com.sprint.mission.discodeit.repository.file;

import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.repository.MessageRepository;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.beans.factory.annotation.Value;

@Repository
@ConditionalOnProperty(
        prefix = "discodeit.repository",
        name = "type",
        havingValue = "file"
)
public class FileMessageRepository implements MessageRepository {
    private final Path filePath;

    public FileMessageRepository(
            @Value("${discodeit.repository.file-directory:.discodeit}") String fileDirectory
    ) {
        this.filePath = Path.of(
                System.getProperty("user.dir"),
                fileDirectory,
                Message.class.getSimpleName(),
                "messages.ser"
        );
    }

    @SuppressWarnings("unchecked")
    private Map<UUID, Message> load() {
        if (!Files.exists(filePath)) {
            return new HashMap<>();
        }
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(filePath.toFile()))) {
            return (Map<UUID, Message>) in.readObject();
        }
        catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException("파일을 읽지 못했습니다: " + filePath, e);
        }
    }

    private void write(Map<UUID, Message> data) {
        try {
            Files.createDirectories(filePath.getParent());

            try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(filePath.toFile()))) {
                out.writeObject(data);
            }
        } catch (IOException e) {
            throw new RuntimeException("파일에 쓰지 못했습니다: " + filePath, e);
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
        findAllByChannelId(channelId)
                .forEach(message -> deleteById(message.getId()));
    }
}
