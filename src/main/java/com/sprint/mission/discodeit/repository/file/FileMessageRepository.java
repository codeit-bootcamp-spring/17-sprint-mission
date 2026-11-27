package com.sprint.mission.discodeit.repository.file;

import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.repository.MessageRepository;
import com.sprint.mission.discodeit.service.file.FileChannelService;
import com.sprint.mission.discodeit.service.file.FileMessageService;
import com.sprint.mission.discodeit.service.file.FileUserService;
import com.sprint.mission.discodeit.util.FileRepository;

import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class FileMessageRepository implements MessageRepository {
    private final FileRepository<Message> repository;

    public FileMessageRepository(){
        this.repository = new FileRepository<Message>(Paths.get(System.getProperty("user.dir"), "data", "Messages"));
    }

    public Message save(Message message){
        repository.save(message.getId(), message);

        return message;
    }

    public Optional<Message> findById(UUID msgId){
        if (repository.isExists(msgId))
            return Optional.empty();

        return Optional.of(repository.findById(msgId));
    }

    public List<Message> findAll(){
        return repository.findAll();
    }

    public void delete(UUID msgId){
        repository.delete(msgId);
    }

}
