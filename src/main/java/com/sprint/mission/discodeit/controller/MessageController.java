package com.sprint.mission.discodeit.controller;

import com.sprint.mission.discodeit.controller.api.MessageApi;
import com.sprint.mission.discodeit.dto.BinaryContentCreateRequest;
import com.sprint.mission.discodeit.dto.MessageCreateRequest;
import com.sprint.mission.discodeit.dto.MessageUpdateRequest;
import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.service.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
public class MessageController implements MessageApi {
    private final MessageService messageService;

    // POST /api/messages
    @Override
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Message> create(
            @RequestPart("messageCreateRequest")MessageCreateRequest messageCreateRequest,
            @RequestPart(value = "attachments", required = false)List<MultipartFile> attachments
            // form-data로 보내야함
            ) {
        List<BinaryContentCreateRequest> attachmentRequest = BinaryContentRequestConverter.toRequests(attachments);
        Message createdMessage = messageService.create(messageCreateRequest, attachmentRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdMessage);
    }

    // PATCH /api/messages/{messageId}
    @PatchMapping(path = "/{messageId}")
    @Override
    public ResponseEntity<Message> update(
            @PathVariable("messageId") UUID messageId,
            @RequestBody MessageUpdateRequest request
            ) {
        return ResponseEntity.ok(messageService.update(messageId, request));
    }

    // DELETE /api/messages/{messageId}
    @DeleteMapping(path = "/{messageId}")
    @Override
    public ResponseEntity<Void> delete(
            @PathVariable("messageId") UUID messageId
    ) {
        messageService.delete(messageId);
        return ResponseEntity.noContent().build(); //돌려줄 내용이 없으므로 본문없이 204 no Content로 응답
    }

    // GET /api/messages?channelId=~~
    @GetMapping
    @Override
    public ResponseEntity<List<Message>> findAllByChannelId(
            @RequestParam("channelId") UUID channelId
    ) {
        return ResponseEntity.ok(messageService.findAllByChannelId(channelId));
    }

}