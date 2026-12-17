package com.sprint.mission.discodeit.controller;

import com.sprint.mission.discodeit.dto.request.BinaryContentCreateRequest;
import com.sprint.mission.discodeit.dto.request.MessageCreateRequest;
import com.sprint.mission.discodeit.dto.request.MessageUpdateRequest;
import com.sprint.mission.discodeit.entity.Message;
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

    @RequestMapping(path = "/create", method = RequestMethod.POST, consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Message> create(@RequestPart("messageCreateRequest") MessageCreateRequest request, @RequestPart(value = "attachments", required = false) List<MultipartFile> attachments) {

        List<BinaryContentCreateRequest> attachmentRequests = BinaryContentRequestConverter.toRequests(attachments);

        Message message = messageService.create(request, attachmentRequests);

        return ResponseEntity.status(HttpStatus.CREATED).body(message);
    }

    @RequestMapping(path = "/findAllByChannelId", method = RequestMethod.GET)
    public ResponseEntity<List<Message>> findAllByChannelId(@RequestParam("channelId") UUID channelId) {

        return ResponseEntity.ok(messageService.findAllByChannelId(channelId));
    }

    @RequestMapping(path = "/update", method = RequestMethod.PUT)
    public ResponseEntity<Message> update(@RequestParam("messageId") UUID messageId, @RequestBody MessageUpdateRequest request) {

        return ResponseEntity.ok(messageService.update(messageId, request));
    }

    @RequestMapping(path = "/delete", method = RequestMethod.DELETE)
    public ResponseEntity<Void> delete(@RequestParam("messageId") UUID messageId) {

        messageService.delete(messageId);

        return ResponseEntity.noContent().build();
    }
}
