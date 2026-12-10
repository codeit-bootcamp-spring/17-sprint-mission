package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.repository.ChannelRepository;
import com.sprint.mission.discodeit.repository.MessageRepository;
import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.service.MessageService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
@Service
public class BasicMessageService implements MessageService {
    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    private final ChannelRepository channelRepository;

    public BasicMessageService(MessageRepository messageRepository,
                               UserRepository userRepository,
                               ChannelRepository channelRepository) {
        this.messageRepository = messageRepository;
        this.userRepository = userRepository;
        this.channelRepository = channelRepository;
    }

    @Override
    public Message create(String content, UUID channelId, UUID authorId) {
        if(!channelRepository.existsById(channelId)) {
            throw new IllegalArgumentException("채널을 찾을 수 없습니다. id= " +channelId);
        }
        if(!userRepository.existsById(authorId)) {
            throw new IllegalArgumentException("사용자를 찾을 수 없습니다. id= " +authorId);
        }
        Message message = new Message(content, channelId, authorId);
        return messageRepository.save(message);
    }
    @Override
    public Message find(UUID id){ //여기서 id 는 메시지 자체 id 를 말함.
        return messageRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("메시지를 찾을 수 없습니다. id= " + id));
    }
    @Override
    public List<Message> findAll() {
        return messageRepository.findAll();
    }
    @Override
    public Message update(UUID id, String content) {
        Message message =find(id);
        message.update(content);
        return messageRepository.save(message);
    }
    @Override
    public void delete(UUID id) {
        if (!messageRepository.existsById(id)) {
            throw new IllegalArgumentException("메시지를 찾을 수 없습니다. id= " + id);
        }
        messageRepository.deleteById(id);
    }
}
