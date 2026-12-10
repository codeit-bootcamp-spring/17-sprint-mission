package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.repository.MessageRepository;
import com.sprint.mission.discodeit.repository.ChannelRepository;
import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.service.MessageService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class BasicMessageService implements MessageService {
    private final MessageRepository messageRepository;
    private final UserRepository userRepository;       // 추가
    private final ChannelRepository channelRepository; // 추가

    // 생성자에서 세 개를 모두 받도록 수정
    public BasicMessageService(MessageRepository messageRepository, UserRepository userRepository, ChannelRepository channelRepository) {
        this.messageRepository = messageRepository;
        this.userRepository = userRepository;
        this.channelRepository = channelRepository;
    }

    @Override
    public Message create(UUID channelId, UUID authorId, String content) {
        if (!channelRepository.existsById(channelId)) {
            throw new IllegalArgumentException("채널을 찾을 수 없습니다. id=" + channelId);
        }
        if (!userRepository.existsById(authorId)) {
            throw new IllegalArgumentException("사용자를 찾을 수 없습니다. id=" + authorId);
        }

        Message message = new Message(channelId, authorId, content);
        return messageRepository.save(message);
    }

    @Override
    public Message find(UUID messageId){
        return messageRepository.findById(messageId)
                .orElseThrow(() -> new IllegalArgumentException("메시지를 찾을 수 없습니다. id=" + messageId));
    }

    @Override
    public List<Message> findAll(){
        return messageRepository.findAll();
    }

    @Override
    public Message update(UUID messageId, String content){
        Message message = find(messageId);
        message.update(content);
        return messageRepository.save(message);
    }

    @Override
    public void delete(UUID messageId){
        if (!messageRepository.existsById(messageId)){
            throw new IllegalArgumentException("메시지를 찾을 수 없습니다. id=" + messageId);
        }
        messageRepository.deleteById(messageId);
    }
}
