package com.sprint.mission.discodeit.repository.file;

import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.repository.MessageRepository;
import com.sprint.mission.discodeit.util.FileRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
@ConditionalOnProperty(name = "discodeit.repository.type", havingValue = "file")
public class FileMessageRepository implements MessageRepository {
    private final FileRepository<Message> repository;

    public FileMessageRepository(
            @Value("${discodeit.repository.file-directory:data}") String rootDir
    ) {
        this.repository = new FileRepository<Message>(Path.of(System.getProperty("user.dir"), rootDir, "Messages"));
    }

    @Override
    public Message save(Message message) {
        repository.save(message.getId(), message);

        return message;
    }

    @Override
    public Optional<Message> findById(UUID msgId) {
        if (!repository.isExists(msgId))
            return Optional.empty();

        return Optional.of(repository.findById(msgId));
    }

    @Override
    public List<Message> findAll() {
        return repository.findAll();
    }

    @Override
    public List<Message> findAllByChannelId(UUID channelId){
        return repository.findAll().stream()
                .filter(m -> m.getChannelId().equals(channelId))
                .collect(Collectors.toList());
    }

    @Override
    public void delete(UUID msgId) {
        repository.delete(msgId);
    }

}
