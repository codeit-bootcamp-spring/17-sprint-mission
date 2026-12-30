package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.dto.*;
import com.sprint.mission.discodeit.entity.BinaryContent;
import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.exception.BusinessException;
import com.sprint.mission.discodeit.exception.BusinessErrorCode;
import com.sprint.mission.discodeit.repository.BinaryContentRepository;
import com.sprint.mission.discodeit.repository.ChannelRepository;
import com.sprint.mission.discodeit.repository.MessageRepository;
import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.service.MessageService;
import com.sprint.mission.discodeit.utils.DefaultValueUtils;
import com.sprint.mission.discodeit.utils.ValidationUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

@RequiredArgsConstructor
@Service
public class BasicMessageService implements MessageService {
    // --- Fields ---
    private final MessageRepository messageRepository;
    private final ChannelRepository channelRepository;
    private final UserRepository userRepository;
    private final BinaryContentRepository binaryContentRepository;

    // --- MessageService Implementation ---
    @Override
    public MessageDto create(MessageCreateRequest request,
                             List<BinaryContentCreateRequest> attachments) {
        ValidationUtils.requireNonNull(request, "request");
        UUID authorId = userRepository.findById(request.authorId())
                .orElseThrow(() -> new BusinessException(BusinessErrorCode.USER_NOT_FOUND))
                .getId();
        UUID channelId = channelRepository.findById(request.channelId())
                .orElseThrow(() -> new BusinessException(BusinessErrorCode.CHANNEL_NOT_FOUND))
                .getId();
        attachments = Objects.requireNonNullElse(attachments, List.of());

        List<BinaryContent> binaryContents = attachments.stream()
                .map(file ->
                        new BinaryContent(file.fileName(), file.contentType(), file.bytes()))
                .toList();

        List<UUID> attachmentIds = binaryContents.stream().map(BinaryContent::getId).toList();
        Message message = new Message(request.content(), authorId, channelId, attachmentIds);

        binaryContents.forEach(binaryContentRepository::save);
        messageRepository.save(message);

        return toDto(message);
    }

    @Override
    public MessageDto find(UUID id) {
        Message entity = messageRepository.findById(id)
                .orElseThrow(() -> new BusinessException(BusinessErrorCode.MESSAGE_NOT_FOUND));

        return toDto(entity);
    }

    @Override
    public List<MessageDto> findAllByChannelId(UUID channelId) {
        List<Message> messages = messageRepository.findAllByChannelId(channelId);

        return messages.stream().map(this::toDto).toList();
    }

    @Override
    public MessageDto update(UUID id, MessageUpdateRequest request) {
        Message message = messageRepository.findById(id)
                .orElseThrow(() -> new BusinessException(BusinessErrorCode.MESSAGE_NOT_FOUND));
        ValidationUtils.requireNonNull(request, "request");

        String newContent = DefaultValueUtils.defaultIfEmpty(request.newContent(), message.getContent());

        if (message.update(newContent))
            messageRepository.save(message);

        return toDto(message);
    }

    @Override
    public void delete(UUID id) {
        messageRepository.findById(id)
                .orElseThrow(() -> new BusinessException(BusinessErrorCode.MESSAGE_NOT_FOUND));

        messageRepository.deleteById(id);
        //바이너리컨텐츠는 바로 삭제하지 않음.
        //추후에 한번에 모아서 삭제
        //message.getAttachmentIds().forEach(binaryContentRepository::deleteById);
    }

    // --- Private Methods ---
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
