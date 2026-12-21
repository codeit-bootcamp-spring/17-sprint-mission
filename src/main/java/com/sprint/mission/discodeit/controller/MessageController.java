package com.sprint.mission.discodeit.controller;

import com.sprint.mission.discodeit.dto.BinaryContentCreateRequest;
import com.sprint.mission.discodeit.dto.MessageCreateRequest;
import com.sprint.mission.discodeit.dto.MessageDto;
import com.sprint.mission.discodeit.dto.MessageUpdateRequest;
import com.sprint.mission.discodeit.service.MessageService;
import com.sprint.mission.discodeit.util.BinaryContentRequestConverter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
public class MessageController {

  private final MessageService messageService;

  @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public ResponseEntity<MessageDto> create(
      @RequestPart("request") MessageCreateRequest request,
      @RequestPart(value = "attachments", required = false) List<MultipartFile> attachments) {

    List<BinaryContentCreateRequest> attachmentRequests =
        BinaryContentRequestConverter.toRequests(attachments);
    MessageDto createdMessage = messageService.create(request, attachmentRequests);
    return ResponseEntity.status(HttpStatus.CREATED).body(createdMessage);
  }

  @GetMapping(path = "/{channelId}")
  public ResponseEntity<List<MessageDto>> findAllByChannelId(
      @PathVariable("channelId") UUID channelId) {
    List<MessageDto> messages = messageService.findAllByChannelId(channelId);
    return ResponseEntity.ok(messages);
  }

  @PatchMapping(path = "/{messageId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public ResponseEntity<MessageDto> update(
      @PathVariable("messageId") UUID messageId,
      @RequestPart("request") MessageUpdateRequest request,
      @RequestPart(value = "attachments", required = false) List<MultipartFile> attachments) {
    // 첨부 파일 수정
    List<BinaryContentCreateRequest> attachmentRequests =
        BinaryContentRequestConverter.toRequests(attachments);
    MessageDto updatedMessage = messageService.update(messageId, request, attachmentRequests);
    return ResponseEntity.ok(updatedMessage);
  }

  @DeleteMapping(path = "/{messageId}")
  public ResponseEntity<Void> delete(@PathVariable("messageId") UUID messageId) {
    messageService.delete(messageId);
    return ResponseEntity.noContent().build();
  }
}
