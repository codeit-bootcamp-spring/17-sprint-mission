package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.dto.BinaryContentCreateRequest;
import com.sprint.mission.discodeit.dto.MessageCreateRequest;
import com.sprint.mission.discodeit.dto.MessageUpdateRequest;

import com.sprint.mission.discodeit.entity.BinaryContent;
import com.sprint.mission.discodeit.entity.Message;

import com.sprint.mission.discodeit.repository.BinaryContentRepository;
import com.sprint.mission.discodeit.repository.MessageRepository;
import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.repository.ChannelRepository;

import com.sprint.mission.discodeit.service.MessageService;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BasicMessageService implements MessageService {

    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    private final ChannelRepository channelRepository;
    private final BinaryContentRepository binaryContentRepository;

    @Override
    public Message create(
            MessageCreateRequest request,
            List<BinaryContentCreateRequest> attachments
    ) {
        //1.채널 존재 확인
        if (!channelRepository.existsById(request.channelId())) {
            throw new IllegalArgumentException("채널을 찾을 수 없습니다. id=" + request.channelId());
        }
        //2.작성자 존재 확인
        if(!userRepository.existsById(request.authorId())) {
            throw new IllegalArgumentException("사용자를 찾을 수 없습니다. id=" + request.authorId());
        }
        //3,첨부 파일 저장 후 ID 수집
        List<UUID> attachmentIds = new ArrayList<>();

        for(BinaryContentCreateRequest attachment : attachments) {
            BinaryContent binaryContent = new BinaryContent(
                    attachment.fileName(),
                    attachment.contentType(),
                    attachment.bytes()
            );

            BinaryContent saved = binaryContentRepository.save(binaryContent);
            attachmentIds.add(saved.getId());
        }
        //4. 메세지 생성 및 저장
        Message message = new Message(
                request.content(),
                request.channelId(),
                request.authorId(),
                attachmentIds
        );
        return messageRepository.save(message);
    }
    @Override
    public Message find(UUID messageId) {
        return messageRepository.findById(messageId)
                .orElseThrow(() ->new NoSuchElementException(
                        "메세지를 찾을 수 없습니다. id=" + messageId
                ));
    }

    @Override
    public List<Message> findAllByChannelId(UUID channelId) {
        return messageRepository.findAllByChannelId(channelId);
    }

    @Override
    public Message update(UUID messageId, MessageUpdateRequest request) {
        //1. 메세지 조회
        Message message = find(messageId);
        //2. 내용 수정
        message.update(request.content());
        //3. 수정된 메세지 저장
        return messageRepository.save(message);
    }

    @Override
    public void delete(UUID messageId) {
        //1. 메세지 조회
        Message message = find(messageId);
        //2. 첨부 파일 삭제
        for(UUID attachmentId : message.getAttachmentIds()) {
            binaryContentRepository.deleteById(attachmentId);
        }
        //3. 메세지 삭제
        messageRepository.deleteById(messageId);
    }
}
