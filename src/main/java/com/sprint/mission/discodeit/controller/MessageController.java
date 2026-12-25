package com.sprint.mission.discodeit.controller;

import com.sprint.mission.discodeit.controller.api.MessageApi;
import com.sprint.mission.discodeit.dto.*;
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

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Override
    public ResponseEntity<MessageDto> create(
            @RequestPart("messageCreateRequest") MessageCreateRequest messageCreateRequest,
            @RequestPart(value = "attachments", required = false) List<MultipartFile> attachments
    ){
        List<BinaryContentCreateRequest> attachmentRequests = BinaryContentRequestConverter.toRequests(attachments);
        MessageDto createdMessage = messageService.create(messageCreateRequest, attachmentRequests);

        return ResponseEntity.status(HttpStatus.CREATED).body(createdMessage);
    }

    @GetMapping
    @Override
    public ResponseEntity<List<MessageDto>> findAll(@RequestParam("channelId") UUID channelId) {
        List<MessageDto> messages = messageService.findAllByChannelId(channelId);
        return ResponseEntity.ok(messages);
    }

    @PatchMapping(path = "/{messageId}")
    @Override
    public ResponseEntity<MessageDto> update(
            @PathVariable("messageId") UUID messageId,
            @RequestBody MessageUpdateRequest messageUpdateRequest
    ) {
        MessageDto updatedMessage = messageService.update(messageId, messageUpdateRequest);
        return ResponseEntity.ok(updatedMessage);
    }

    @DeleteMapping(path = "/{messageId}")
    @Override
    public ResponseEntity<Void> delete(@PathVariable("messageId") UUID messageId){
        messageService.delete(messageId);
        return ResponseEntity.noContent().build();
    }
}
