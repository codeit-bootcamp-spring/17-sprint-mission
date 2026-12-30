package com.sprint.mission.discodeit.controller;

import com.sprint.mission.discodeit.controller.api.MessageApi;
import com.sprint.mission.discodeit.dto.BinaryContentCreateRequest;
import com.sprint.mission.discodeit.dto.MessageCreateRequest;
import com.sprint.mission.discodeit.dto.MessageDto;
import com.sprint.mission.discodeit.dto.MessageUpdateRequest;
import com.sprint.mission.discodeit.service.MessageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping(path = "/api/messages")
@RequiredArgsConstructor
public class MessageController implements MessageApi {

    private final MessageService messageService;

    // ---  POST    /api/messages : Message 생성 ---
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Override
    public ResponseEntity<MessageDto> create(
            @Valid @RequestPart("messageCreateRequest") MessageCreateRequest request,
            @RequestPart(value = "attachments", required = false) List<MultipartFile> attachments
    ) {
        List<BinaryContentCreateRequest> binaryContentCreateRequests = BinaryContentRequestConverter.toRequests(attachments);
        MessageDto messageDto = messageService.create(request, binaryContentCreateRequests);
        return ResponseEntity.status(HttpStatus.CREATED).body(messageDto);
    }

    // ---  PATCH   /api/messages/{messageId} : Message 내용 수정 ---
    @PatchMapping(path = "/{messageId}")
    @Override
    public ResponseEntity<MessageDto> update(
            @PathVariable ("messageId") UUID messageId,
            @RequestBody @Valid MessageUpdateRequest request
    ) {
        MessageDto messageDto = messageService.update(messageId, request);
        return ResponseEntity.ok(messageDto);
    }

    // ---  GET     /api/messages?channelId= : Channel의 Message 목록 조회 ---
    @GetMapping
    @Override
    public ResponseEntity<List<MessageDto>> findAllByChannelId(
            @RequestParam("channelId") UUID channelId
    ) {
        List<MessageDto> messageDtos = messageService.findAllByChannelId(channelId);
        return ResponseEntity.ok(messageDtos);
    }

    // ---  DELETE  /api/messages/{messageId} : Message 삭제 ---
    @DeleteMapping(path = "/{messageId}")
    @Override
    public ResponseEntity<Void> delete(
            @PathVariable ("messageId") UUID messageId
    ) {
        messageService.delete(messageId);
        return ResponseEntity.noContent().build();
    }
}
