package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.repository.ChannelRepository;
import com.sprint.mission.discodeit.repository.MessageRepository;
import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.repository.file.FileChannelRepository;
import com.sprint.mission.discodeit.repository.file.FileMessageRepository;
import com.sprint.mission.discodeit.repository.file.FileUserRepository;
import com.sprint.mission.discodeit.service.MessageService;

import java.util.List;
import java.util.UUID;

public class BasicMessageService implements MessageService {
    private final MessageRepository messageRepository;
    private final UserRepository userRepository ;
    private final ChannelRepository channelRepository ;


    public BasicMessageService(MessageRepository messageRepository,UserRepository userRepository, ChannelRepository channelRepository) {
        this.messageRepository = messageRepository;
        this. userRepository = userRepository;
        this.channelRepository = channelRepository;
    }

    @Override
    public Message create(UUID channelId,UUID authorId,String content) {
        Message message = new Message(channelId,authorId,content);
        return messageRepository.save(message);
    }

    @Override
    public Message find(UUID messageId) {
        return messageRepository.findById(messageId)
                .orElseThrow(() -> new IllegalArgumentException("메세지를 찾을 수 없습니다. id=" + messageId));
    }

    @Override
    public List<Message> findAll() {
        return messageRepository.findAll();
    }

    @Override
    public Message update(UUID MessageId,String content) {
        Message message = find(MessageId);
        message.update(content);
        return messageRepository.save(message);   // 파일 저장소라면 이 줄이 있어야 파일에 반영됩니다.
    }

    @Override
    public void delete(UUID messageId) {
        if (!messageRepository.existsById(messageId)) {
            throw new IllegalArgumentException("메세지를 찾을 수 없습니다. id=" + messageId);
        }
        messageRepository.deleteById(messageId);
    }
}
