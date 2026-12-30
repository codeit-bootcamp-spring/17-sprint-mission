package com.sprint.mission.discodeit.controller;

import com.sprint.mission.discodeit.controller.api.MessageApi;
import com.sprint.mission.discodeit.dto.BinaryContentRequest;
import com.sprint.mission.discodeit.dto.MessageCreateRequest;
import com.sprint.mission.discodeit.dto.MessageDto;
import com.sprint.mission.discodeit.dto.MessageUpdateRequest;
import com.sprint.mission.discodeit.service.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

///메시지 보내기
/// 수정
/// 삭제
/// 특정 채널의 메시지 조회
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/messages")
public class MessageController implements MessageApi {
    private final MessageService messageService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Override
    public ResponseEntity<MessageDto> create(
            @RequestPart("messageCreateRequest") MessageCreateRequest req,
            @RequestPart(value = "attachments", required = false) List<MultipartFile> attachments) {
        List<BinaryContentRequest> binaryContentRequests = new ArrayList<>();
        if(attachments != null){
            for (MultipartFile x : attachments) {
                if (x.isEmpty()) continue;
                binaryContentRequests.add(BinaryContentRequest.of(x));
            }
        }

        MessageDto message = messageService.create(req, binaryContentRequests);
        return ResponseEntity.status(HttpStatus.CREATED).body(message);
    }

    @PatchMapping(path = "/{messageId}")
    @Override
    public ResponseEntity<MessageDto> update(@PathVariable("messageId") UUID messageId, @RequestBody MessageUpdateRequest req){
        return ResponseEntity.ok(messageService.update(req, messageId));
    }

    @DeleteMapping(path = "/{messageId}")
    @Override
    public ResponseEntity<Void> delete(@PathVariable("messageId") UUID messageId){
        messageService.delete(messageId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    @Override
    public ResponseEntity<List<MessageDto>> findAllByChannelId(@RequestParam UUID channelId){
        List<MessageDto> list = messageService.findAllByChannelId(channelId);

        return ResponseEntity.ok(list);
    }
}
