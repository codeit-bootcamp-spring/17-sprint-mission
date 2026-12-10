package com.sprint.mission.discodeit.service.file;

import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.repository.MessageRepository;
import com.sprint.mission.discodeit.service.ChannelService;
import com.sprint.mission.discodeit.service.MessageService;
import com.sprint.mission.discodeit.service.UserService;
import com.sprint.mission.discodeit.util.FileRepository;

import java.nio.file.Paths;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.stream.Collectors;

/*public class FileMessageService implements MessageService {
    private final MessageRepository messageRepository;
    private final UserService userService;
    private final ChannelService channelService;

    public FileMessageService(MessageRepository messageRepository,
                              UserService userService, ChannelService channelService)
    {
        this.messageRepository = messageRepository;
        this.userService = userService;
        this.channelService = channelService;
    }


    @Override
    public Message create(UUID userId, UUID channelId, String text) {

        userService.findById(userId);
        channelService.findById(channelId);

        Message message = new Message(text, userId, channelId, List.of());

        messageRepository.save(message);

        return message;
    }

    @Override
    public Message findById(UUID msgId) {

        return messageRepository.findById(msgId)
                .orElseThrow(() -> new NoSuchElementException("메시지를 찾을 수 없습니다" + msgId));
    }

    @Override
    public List<Message> findByChannel(UUID channelId) {
        channelService.findById(channelId);

        return messageRepository.findAll().stream()
                .filter(m -> m.getChannelId().equals(channelId))
                .sorted(Comparator.comparing(Message::getCreatedAt))
                .collect(Collectors.toList());
    }

    @Override
    public List<Message> findByUser(UUID userId) {
        userService.findById(userId);

        return messageRepository.findAll().stream()
                .filter(m -> m.getUserId().equals(userId))
                .sorted(Comparator.comparing(Message::getCreatedAt))
                .collect(Collectors.toList());
    }

    @Override
    public Message update(UUID msgId, String text) {
        Message message = findById(msgId);

        message.update(text);

        messageRepository.save(message);

        return message;
    }

    @Override
    public void delete(UUID msgId) {

        findById(msgId);

        messageRepository.delete(msgId);

    }
}*/
