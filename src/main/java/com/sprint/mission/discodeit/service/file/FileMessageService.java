package com.sprint.mission.discodeit.service.file;

import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.service.MessageService;
import com.sprint.mission.discodeit.util.FileRepository;

import java.nio.file.Paths;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

public class FileMessageService implements MessageService {


    public FileMessageService()
    {

    }


    @Override
    public Message create(UUID userId, UUID channelId, String text) {

        userService.findById(userId);
        channelService.findById(channelId);

        Message message = new Message(text, userId, channelId);

        repository.save(message.getId(), message);

        return message;
    }

    @Override
    public Message findById(UUID msgId) {
        if (!repository.isExists(msgId))
            throw new NoSuchElementException("메시지를 찾을 수 없습니다" + msgId);

        return repository.findById(msgId);
    }

    @Override
    public List<Message> findByChannel(UUID channelId) {
        channelService.findById(channelId);

        return repository.findAll().stream()
                .filter(m -> m.getChannelId().equals(channelId))
                .sorted(Comparator.comparing(Message::getCreatedAt))
                .toList();
    }

    @Override
    public List<Message> findByUser(UUID userId) {
        userService.findById(userId);

        return repository.findAll().stream()
                .filter(m -> m.getUserId().equals(userId))
                .sorted(Comparator.comparing(Message::getCreatedAt))
                .toList();
    }

    @Override
    public Message update(UUID msgId, String text) {
        Message message = findById(msgId);

        message.update(text);

        repository.save(msgId, message);

        return message;
    }

    @Override
    public void delete(UUID msgId) {

        findById(msgId);

        repository.delete(msgId);

    }
}
