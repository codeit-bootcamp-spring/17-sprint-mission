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

import java.util.*;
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

    private void validateUserExists(UUID userId){
        userRepository.findById(userId)
                .orElseThrow(()-> new NoSuchElementException("사용자를 찾을 수 없습니다" + userId));
    }

    private void validateChannelExists(UUID channelId){
        channelRepository.findById(channelId)
                .orElseThrow(()-> new NoSuchElementException("채널을 찾을 수 없습니다" + channelId));
    }


    @Override
    public MessageDto create(MessageCreateRequest request) {
        return create(request, null);
    }

    @Override
    public MessageDto create(MessageCreateRequest request, BinaryContentCreateRequest attachment) {
        validateUserExists(request.userId());
        validateChannelExists(request.channelId());

        List<UUID> attachments = new ArrayList<>();

        if (attachment != null) {
            BinaryContent newAttachment = new BinaryContent(
                    attachment.filename(),
                    attachment.contentType(),
                    attachment.bytes()
            );

            binaryContentRepository.save(newAttachment);
            attachments.add(newAttachment.getId());

        }

        Message message = new Message(request.text(), request.userId(), request.channelId(), attachments);
        messageRepository.save(message);

        return toDto(message);
    }

    @Override
    public MessageDto find(UUID msgId) {

        return toDto(findMessage(msgId));

    }

    @Override
    public List<MessageDto> findByChannel(UUID channelId) {
        validateChannelExists(channelId);

        return messageRepository.findAll().stream()
                .filter(m -> m.getChannelId().equals(channelId))
                .sorted(Comparator.comparing(Message::getCreatedAt))
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<MessageDto> findByUser(UUID userId) {
        validateUserExists(userId);

        return messageRepository.findAll().stream()
                .filter(m -> m.getUserId().equals(userId))
                .sorted(Comparator.comparing(Message::getCreatedAt))
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public MessageDto update(UUID msgId, MessageCreateRequest request) {

        Message message = findMessage(msgId);

        message.update(request.text());

        messageRepository.save(message);

        return toDto(message);
    }

    @Override
    public void delete(UUID msgId) {
        Message message = findMessage(msgId);

        for (UUID attachmentId : message.getAttachmentIds()) {
            binaryContentRepository.delete(attachmentId);
        }

        messageRepository.delete(msgId);
    }
}
