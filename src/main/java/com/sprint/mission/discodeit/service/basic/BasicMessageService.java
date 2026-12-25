package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.dto.BinaryContentCreateRequest;
import com.sprint.mission.discodeit.dto.MessageCreateRequest;
import com.sprint.mission.discodeit.dto.MessageDto;
import com.sprint.mission.discodeit.dto.MessageUpdateRequest;
import com.sprint.mission.discodeit.entity.BinaryContent;
import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.repository.BinaryContentRepository;
import com.sprint.mission.discodeit.repository.MessageRepository;
import com.sprint.mission.discodeit.repository.ChannelRepository;
import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.service.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BasicMessageService implements MessageService {
    private final MessageRepository messageRepository;
    private final ChannelRepository channelRepository;
    private final UserRepository userRepository;
    private final BinaryContentRepository binaryContentRepository; // 추가

    @Override
    public MessageDto create(MessageCreateRequest request, List<BinaryContentCreateRequest> attachments) {
        UUID channelId = request.channelId();
        UUID authorId = request.authorId();

        if (!channelRepository.existsById(channelId)) {
            throw new NoSuchElementException("Channel with id " + channelId + " not found");
        }
        if (!userRepository.existsById(authorId)) {
            throw new NoSuchElementException("User with id " + authorId + " not found");
        }

        List<UUID> attachmentIds = (attachments == null ? List.<BinaryContentCreateRequest>of() : attachments)
                .stream()
                .map(attachment -> binaryContentRepository.save(
                        new BinaryContent(attachment.filename(), attachment.contentType(), attachment.bytes())
                ).getId())
                .toList();

        Message message = new Message( channelId, authorId, request.content(), attachmentIds);
        Message savedMessage = messageRepository.save(message);
        return toDto(savedMessage);
    }

    @Override
    public MessageDto find(UUID messageId) {
        return messageRepository.findById(messageId)
                .map(this::toDto)
                .orElseThrow(() -> new NoSuchElementException("Message with id " + messageId + " not found"));
    }

    @Override
    public List<MessageDto> findAllByChannelId(UUID channelId) {
        return messageRepository.findAllByChannelId(channelId).stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    public MessageDto update(UUID messageId, MessageUpdateRequest request) {
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new NoSuchElementException("Message with id " + messageId + " not found"));

        message.update(request.content());
        Message updatedMessage = messageRepository.save(message);
        return toDto(updatedMessage);
    }

    @Override
    public void delete(UUID messageId) {
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new NoSuchElementException("Message with id " + messageId + " not found"));

        message.getAttachmentIds()
                .forEach(binaryContentRepository::deleteById);

        messageRepository.deleteById(messageId);
    }

    private MessageDto toDto(Message message) {
        return new MessageDto( message.getId(),  message.getCreatedAt(),  message.getUpdatedAt(),  message.getContent(), message.getChannelId(), message.getAuthorId(), message.getAttachmentIds() );
    }
}
