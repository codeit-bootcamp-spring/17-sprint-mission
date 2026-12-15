package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.dto.BinaryContentCreateRequest;
import com.sprint.mission.discodeit.dto.MessageCreateRequest;
import com.sprint.mission.discodeit.dto.MessageDto;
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

import java.util.*;

@Service
@RequiredArgsConstructor
public class BasicMessageService implements MessageService {

    private final MessageRepository messageRepository;
    private final ChannelRepository channelRepository;
    private final UserRepository userRepository;
    private final BinaryContentRepository binaryContentRepository;

    @Override
    public MessageDto create(MessageCreateRequest request, List<BinaryContentCreateRequest> attachments) {
        // 1. 채널과 작성자 존재 여부 확인
        if (!channelRepository.existsById(request.channelId())){
            throw new IllegalArgumentException("채널을 찾을 수 없습니다: id=" + request.channelId());
        }
        if (!userRepository.existsById(request.authorId())){
            throw new IllegalArgumentException("사용자를 찾을 수 없습니다: id=" + request.authorId());
        }
        List<UUID> attachmentIds = new ArrayList<>();
        // 2. 첨부 파일들을 하나씩 BinaryContent 로 저장해 id 를 리스트에 모음
        for (BinaryContentCreateRequest attachment : attachments){

            BinaryContent content = new BinaryContent(attachment.fileName(),
                    attachment.contentType(), attachment.bytes());
            binaryContentRepository.save(content);

            attachmentIds.add(content.getId());
        }
        Message message = new Message(request.content(), request.channelId(), request.authorId(),
                attachmentIds);
        messageRepository.save(message);
        return toDto(message);
    }

    @Override
    public MessageDto find(UUID messageId) {
        return toDto(findMessage(messageId));
    }

    @Override
    public List<MessageDto> findAllByChannelId(UUID channelId) {
        return messageRepository.findAllByChannelId(channelId).stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    public MessageDto update(UUID messageId, MessageUpdateRequest request,
                             List<BinaryContentCreateRequest> attachments) {
        Message message = findMessage(messageId);

        List<UUID> attachmentIds = message.getAttachmentIds();

        // 1. 바꾸려는 첨부 파일이 존재한다면
        if (!attachments.isEmpty()){

            List<UUID> newAttachmentIds = new ArrayList<>();

            for (BinaryContentCreateRequest attachment : attachments){

                // 첨부 파일을 BinaryContent 로 변환한 후 저장
                BinaryContent content = new BinaryContent(attachment.fileName(), attachment.contentType(),
                        attachment.bytes());

                binaryContentRepository.save(content);
                newAttachmentIds.add(content.getId());
            }
            // 새 첨부 파일이 저장되었다면 이전 첨부 파일 삭제
            for (UUID originAttachmentId : attachmentIds){
                binaryContentRepository.deleteById(originAttachmentId);
            }
            attachmentIds = newAttachmentIds;
        }

        message.update(request.content(), attachmentIds);
        messageRepository.save(message);

        return toDto(message);
    }

    @Override
    public void delete(UUID messageId) {
        // 1. 메시지 조회
        Message message = findMessage(messageId);
        // 2. 첨부 파일 리스트 조회 후 삭제
        List<UUID> attachmentIds = message.getAttachmentIds();
        for(UUID id : attachmentIds){
            binaryContentRepository.deleteById(id);
        }
        // 3. 메시지 삭제
        messageRepository.deleteById(messageId);
    }

    @Override
    public Message findMessage(UUID messageId) {
        return messageRepository.findById(messageId)
                .orElseThrow(() -> new NoSuchElementException("메시지를 찾을 수 없습니다. id=" + messageId));
    }

    public MessageDto toDto(Message message){

        return new MessageDto(message.getId(), message.getCreatedAt(),
                message.getUpdatedAt(), message.getContent(), message.getChannelId(),
                message.getAuthorId(), message.getAttachmentIds());
    }
}
