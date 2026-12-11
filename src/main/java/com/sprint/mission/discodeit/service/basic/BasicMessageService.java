package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.repository.ChannelRepository;
import com.sprint.mission.discodeit.repository.MessageRepository;
import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.service.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@RequiredArgsConstructor
@Service
public class BasicMessageService implements MessageService {
    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    private final ChannelRepository channelRepository;

    private void validateId(UUID userId, UUID channelId){
        if (userRepository.findById(userId).isEmpty()) {
            throw new IllegalArgumentException("존재하지 않는 사용자입니다." + userId);
        }

        if (channelRepository.findById(channelId).isEmpty()) {
            throw new IllegalArgumentException("존재하지 않는 채널입니다." + channelId);
        }
    }

    @Override
    public Message create(UUID userId, UUID channelId, List<UUID> attachmentIds, String text) {
        validateId(userId, channelId);
        Message message = new Message(userId,channelId, attachmentIds, text);
        return messageRepository.save(message);
    }

    @Override
    public Message find(UUID id) {
        return messageRepository.findById(id).orElseThrow(() -> new NoSuchElementException("메시지를 찾을 수 없습니다." + id));
    }

    @Override
    public List<Message> findAll() {
        return messageRepository.findAll();
    }

    @Override
    public void update(UUID id, String text) {
        Message message = find(id);

        message.updateText(text);
        messageRepository.save(message);
    }

    @Override
    public void delete(UUID id) {
        messageRepository.deleteById(id);
    }

    @Override
    public List<Message> findByText(String text) {
        return messageRepository.findByText(text);
    }
}
