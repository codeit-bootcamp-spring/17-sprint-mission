package com.sprint.mission.discodeit.controller;

import com.sprint.mission.discodeit.dto.BinaryContentCreateRequest;
import com.sprint.mission.discodeit.dto.MessageCreateRequest;
import com.sprint.mission.discodeit.dto.MessageDto;
import com.sprint.mission.discodeit.dto.MessageUpdateRequest;
import com.sprint.mission.discodeit.entity.BinaryContent;
import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.repository.MessageRepository;
import com.sprint.mission.discodeit.service.MessageService;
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
@RequestMapping("/api/message")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;

    @RequestMapping(path="/create", method = RequestMethod.POST,
    consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<MessageDto> create(
            @RequestPart ("request") MessageCreateRequest request,
            @RequestPart(value = "attachments", required = false) List<MultipartFile> attachments){

        List<BinaryContentCreateRequest> attachmentRequests =
                BinaryContentRequestConverter.toRequests(attachments);
        MessageDto createdMessage = messageService.create(request, attachmentRequests);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdMessage);
    }

    @RequestMapping(path="/update", method = RequestMethod.PUT,
    consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<MessageDto> update(@RequestParam("messageId") UUID messageId,
                                             @RequestPart("request") MessageUpdateRequest request,
                                             @RequestPart(value="attachments", required = false) List<MultipartFile> attachments){

        List<BinaryContentCreateRequest> attachmentRequests =
                BinaryContentRequestConverter.toRequests(attachments);
        MessageDto updatedMessage = messageService.update(messageId, request, attachmentRequests);
        return ResponseEntity.ok(updatedMessage);
    }


}
