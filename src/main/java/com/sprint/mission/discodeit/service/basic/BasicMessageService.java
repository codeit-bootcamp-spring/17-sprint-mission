package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.dto.BinaryContentRequest;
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

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@RequiredArgsConstructor
@Service
public class BasicMessageService implements MessageService {
    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    private final ChannelRepository channelRepository;
    private final BinaryContentRepository binaryContentRepository;

    private void validateId(UUID userId, UUID channelId){
        if (userRepository.findById(userId).isEmpty()) {
            throw new IllegalArgumentException("존재하지 않는 사용자입니다." + userId);
        }

        if (channelRepository.findById(channelId).isEmpty()) {
            throw new IllegalArgumentException("존재하지 않는 채널입니다." + channelId);
        }
    }

    private List<UUID> resolveBinaryContentsRequest(List<BinaryContentRequest> req){
        List<UUID> result = new ArrayList<>();
        if(req == null || req.isEmpty()) return result;

        req.forEach(x -> result.add(
                binaryContentRepository.save(new BinaryContent(x.fileName(), x.contentType(), x.bytes())).getId()));

        return result;
    }

    @Override
    public MessageDto create(MessageCreateRequest req, List<BinaryContentRequest> binaryContentRequests) {
        validateId(req.authorId(), req.channelId());
        List<UUID> attachmentIds = resolveBinaryContentsRequest(binaryContentRequests);

        Message message = new Message(req.authorId(), req.channelId(), attachmentIds, req.content());
        return MessageDto.of(messageRepository.save(message));
    }

    @Override
    public MessageDto find(UUID id) {
        return MessageDto.of(messageRepository.findById(id).orElseThrow(() -> new NoSuchElementException("메시지를 찾을 수 없습니다." + id)));
    }

    @Override
    public List<MessageDto> findAll() {
        return messageRepository.findAll().stream()
                .map(MessageDto::of)
                .toList();
    }

    @Override
    public List<MessageDto> findAllByChannelId(UUID channelId) {
        return messageRepository.findAllByChannelId(channelId).stream()
                .map(MessageDto::of)
                .toList();
    }

    //스펙의 patch는 텍스트 수정 기능이 없어서 나중에 복구하게 될 수 있으니 지우지 않고 주석처리
//    @Override
//    public void update(MessageUpdateRequest req) {
//        Message message = messageRepository.findById(req.messageId()).orElseThrow(() -> new NoSuchElementException("메시지를 찾을 수 없습니다: " + req.messageId()));
//        if(!message.getAuthorId().equals(req.userId())) throw new IllegalStateException("작성자만 수정할 수 있습니다.");
//
//        if(req.text() != null && !req.text().isBlank() && !req.text().equals(message.getText())){
//            message.updateText(req.text());
//        }
//        if(req.attachments() != null){
//            message.getAttachmentIds().forEach(binaryContentRepository::deleteById);
//            message.updateContents(resolveBinaryContentsRequest(req.attachments()));
//        }
//        messageRepository.save(message);
//    }
    @Override
    public void update(MessageUpdateRequest req, UUID messageId) {
        Message message = messageRepository.findById(messageId).orElseThrow(() -> new NoSuchElementException("메시지를 찾을 수 없습니다: " + messageId));
        if (req.newContent() != null && !req.newContent().isBlank() && !req.newContent().equals(message.getContent())) {
            message.updateText(req.newContent());
        }
        messageRepository.save(message);
    }

    @Override
    public void delete(UUID id) {
        Message message = messageRepository.findById(id).orElseThrow(() -> new NoSuchElementException("메시지를 찾을 수 없습니다: " + id));
        message.getAttachmentIds().forEach(binaryContentRepository::deleteById);

        messageRepository.deleteById(id);
    }

    @Override
    public List<MessageDto> findByText(String text) {
        return messageRepository.findByText(text).stream()
                .map(MessageDto::of)
                .toList();
    }
}
