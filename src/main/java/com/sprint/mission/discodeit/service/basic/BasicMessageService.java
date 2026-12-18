package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.dto.BinaryContentCreateRequest;
import com.sprint.mission.discodeit.dto.MessageCreateRequest;
import com.sprint.mission.discodeit.dto.MessageUpdateRequest;
import com.sprint.mission.discodeit.entity.BinaryContent;
import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.repository.BinaryContentRepository;
import com.sprint.mission.discodeit.repository.ChannelRepository;
import com.sprint.mission.discodeit.repository.MessageRepository;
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
    private final BinaryContentRepository binaryContentRepository;

    @Override
    public Message create(MessageCreateRequest request, List<BinaryContentCreateRequest> attachments) {
        if (!channelRepository.existsById(request.channelId())) {
            throw new NoSuchElementException("Channel with id " + request.channelId() + " not found");
        }
        if (!userRepository.existsById(request.authorId())) {
            throw new NoSuchElementException("Author with id " + request.authorId() + " not found");
        }

        List<UUID> attachmentIds = attachments.stream()
                .map(a -> binaryContentRepository.save(
                        new BinaryContent(a.fileName(), a.contentType(), a.bytes())).getId())
                .toList();

        Message message = new Message(request.content(), request.channelId(), request.authorId(), attachmentIds);
        return messageRepository.save(message);
    }

    @Override
    public Message find(UUID messageId) {
        return findMessage(messageId);
    }

    @Override
    public List<Message> findAllByChannelId(UUID channelId) {
        return messageRepository.findAllByChannelId(channelId);
    }

    @Override
    public Message update(UUID messageId, MessageUpdateRequest request) {
        Message message = findMessage(messageId);
        message.update(request.newContent());
        return messageRepository.save(message);
    }

    @Override
    public void delete(UUID messageId) {
        Message message = findMessage(messageId);
        message.getAttachmentIds().forEach(binaryContentRepository::deleteById);
        messageRepository.deleteById(messageId);
    }

    private Message findMessage(UUID messageId) {
        return messageRepository.findById(messageId)
                .orElseThrow(() -> new NoSuchElementException("Message with id " + messageId + " not found"));
    }
}