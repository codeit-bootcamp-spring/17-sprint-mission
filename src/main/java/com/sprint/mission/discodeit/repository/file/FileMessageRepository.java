package com.sprint.mission.discodeit.repository.file;

import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.repository.MessageRepository;
import com.sprint.mission.discodeit.util.FileRepository;
import org.springframework.stereotype.Repository;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class FileMessageRepository implements MessageRepository {
    private final FileRepository<Message> repository;

    public FileMessageRepository() {
        this.repository = new FileRepository<Message>(Path.of(System.getProperty("user.dir"), "data", "Messages"));
    }

    public Message save(Message message) {
        repository.save(message.getId(), message);

        return message;
    }

    public Optional<Message> findById(UUID msgId) {
        if (!repository.isExists(msgId))
            return Optional.empty();

        return Optional.of(repository.findById(msgId));
    }

    public List<Message> findAll() {
        return repository.findAll();
    }

    public void delete(UUID msgId) {
        repository.delete(msgId);
    }

}
