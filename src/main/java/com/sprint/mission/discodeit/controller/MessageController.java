package com.sprint.mission.discodeit.controller;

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
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@Controller
@ResponseBody
@RequestMapping(path = "/api/message")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;

    /// 메시지 보내기
    @RequestMapping(path = "/create", method = RequestMethod.POST, consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<MessageDto> create(
            @Valid @RequestPart("messageCreateRequest") MessageCreateRequest request,
            @RequestPart(value = "attachments", required = false) List<MultipartFile> attachments
    ) {
        List<BinaryContentCreateRequest> binaryContentCreateRequests = BinaryContentRequestConverter.toRequests(attachments);
        MessageDto messageDto = messageService.create(request, binaryContentCreateRequests);
        return ResponseEntity.status(HttpStatus.CREATED).body(messageDto);
    }

    /// 메시지 수정
    @RequestMapping(path = "/update", method = RequestMethod.PUT)
    public ResponseEntity<MessageDto> update(
            @RequestParam("messageId") UUID messageId,
            @RequestBody @Valid MessageUpdateRequest request
    ) {
        MessageDto messageDto = messageService.update(messageId, request);
        return ResponseEntity.ok(messageDto);
    }

    /// 메시지 삭제
    @RequestMapping(path = "/delete", method = RequestMethod.DELETE)
    public ResponseEntity<Void> delete(
            @RequestParam("messageId") UUID messageId
    ) {
        messageService.delete(messageId);
        return ResponseEntity.noContent().build();
    }

    /// 특정 채널의 메시지 목록 조회
    @RequestMapping(path = "/findAllByChannelId", method = RequestMethod.GET)
    public ResponseEntity<List<MessageDto>> findAllByChannelId(
            @RequestParam("channelId") UUID channelId
    ) {
        List<MessageDto> messageDtos = messageService.findAllByChannelId(channelId);
        return ResponseEntity.ok(messageDtos);
    }

}
