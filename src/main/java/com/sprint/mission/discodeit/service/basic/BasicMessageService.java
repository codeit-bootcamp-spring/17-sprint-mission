package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.dto.BinaryContentCreateRequest;
import com.sprint.mission.discodeit.dto.MessageCreateRequest;
import com.sprint.mission.discodeit.dto.MessageDto;
import com.sprint.mission.discodeit.entity.BinaryContent;
import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.repository.BinaryContentRepository;
import com.sprint.mission.discodeit.repository.ChannelRepository;
import com.sprint.mission.discodeit.repository.MessageRepository;
import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.service.ChannelService;
import com.sprint.mission.discodeit.service.MessageService;
import com.sprint.mission.discodeit.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BasicMessageService implements MessageService {
    private final MessageRepository messageRepository;
    private final ChannelRepository channelRepository;
    private final UserRepository userRepository;
    private final BinaryContentRepository binaryContentRepository;


    private MessageDto toDto(Message message){
        return new MessageDto(message.getId(), message.getCreatedAt(), message.getUpdatedAt(),
                message.getUserId(), message.getChannelId(), message.getAttachmentIds());
    }

    private Message findMessage(UUID id){
        return messageRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("메시지를 찾을 수 없습니다" + id));
    }


    @Override
    public MessageDto create(MessageCreateRequest request) {
        return create(request, null);
    }

    @Override
    public MessageDto create(MessageCreateRequest request, BinaryContentCreateRequest attachment) {
        userRepository.findById(request.userId());
        channelRepository.findById(request.channelId());

        if (attachment != null) {
            BinaryContent newAttachment = new BinaryContent(
                    attachment.filename(),
                    attachment.bytes()
            );

            binaryContentRepository.save(newAttachment);

        }

        Message message = new Message(request.text(), request.userId(), request.channelId(), List.of());
        messageRepository.save(message);

        return toDto(message);
    }

    @Override
    public MessageDto findById(UUID msgId) {

        return toDto(findMessage(msgId));

    }

    @Override
    public List<MessageDto> findByChannel(UUID channelId) {
        channelRepository.findById(channelId);

        return messageRepository.findAll().stream()
                .filter(m -> m.getChannelId().equals(channelId))
                .sorted(Comparator.comparing(Message::getCreatedAt))
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<MessageDto> findByUser(UUID userId) {
        channelRepository.findById(userId);

        return messageRepository.findAll().stream()
                .filter(m -> m.getUserId().equals(userId))
                .sorted(Comparator.comparing(Message::getCreatedAt))
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public MessageDto update(UUID msgId, MessageCreateRequest request) {
        userRepository.findById(request.userId());
        channelRepository.findById(request.channelId());

        Message message = findMessage(msgId);

        message.update(request.text());

        messageRepository.save(message);

        return toDto(message);
    }

    @Override
    public void delete(UUID msgId) {
        Message message = findMessage(msgId);

        message.



        messageRepository.delete(msgId);
    }
}
