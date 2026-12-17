package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.dto.*;
import com.sprint.mission.discodeit.entity.BinaryContent;
import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.repository.BinaryContentRepository;
import com.sprint.mission.discodeit.repository.ChannelRepository;
import com.sprint.mission.discodeit.repository.MessageRepository;
import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.service.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@RequiredArgsConstructor
@Service
public class BasicMessageService implements MessageService {
    private final MessageRepository messageRepository;
    private final ChannelRepository channelRepository;
    private final UserRepository userRepository;
    private final BinaryContentRepository binaryContentRepository;

    @Override
    public MessageDto create(MessageCreateRequest request,
                             List<BinaryContentCreateRequest> attachments) {
        UUID authorId = request.authorId();
        UUID channelId = request.channelId();

        if (userRepository.findById(authorId) == null) {
            throw new IllegalArgumentException("authorId가 유효하지 않음");
        }
        if (channelRepository.findById(channelId) == null) {
            throw new IllegalArgumentException("channelId가 유효하지 않음");
        }

        Instant now = Instant.now();
        List<UUID> attachmentIds = attachments.stream()
                .map(file -> new BinaryContent(
                        file.fileName(), file.contentType(), file.bytes(), now))
                .map(binaryContentRepository::save)
                .map(BinaryContent::getId)
                .toList();

        Message message = new Message(request.content(), authorId, channelId, attachmentIds, now);
        return toDto(messageRepository.save(message));
    }

    @Override
    public MessageDto find(UUID id) {
        Message entity = messageRepository.findById(id);
        if (entity == null)
            throw new NoSuchElementException("유효하지 않은 id");

        return toDto(entity);
    }

    @Override
    public List<MessageDto> findAllByChannelId(UUID channelId) {
        List<Message> messages = messageRepository.findAllByChannelId(channelId);
        return messages.stream().map(this::toDto).toList();
    }

    @Override
    public MessageDto update(UUID id, MessageUpdateRequest request) {
        Message message = messageRepository.findById(id);
        if (message == null) {
            throw new NoSuchElementException("유효하지 않은 id");
        }

        message.update(request.newContent(), Instant.now());
        return toDto(messageRepository.save(message));
    }

    @Override
    public void delete(UUID id) {
        Message message = messageRepository.findById(id);
        if (message == null) {
            throw new NoSuchElementException("유효하지 않은 id");
        }

        List<UUID> attachmentIds = message.getAttachmentIds();
        if (attachmentIds != null) {
            attachmentIds.forEach(binaryContentRepository::deleteById);
        }

        messageRepository.delete(id);
    }

    private MessageDto toDto(Message message) {
        return new MessageDto(
                message.getId(),
                message.getCreatedAt(),
                message.getUpdatedAt(),
                message.getContent(),
                message.getAuthorId(),
                message.getChannelId(),
                message.getAttachmentIds()
        );
    }
}
