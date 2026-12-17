package com.sprint.mission.discodeit.controller;

import com.sprint.mission.discodeit.dto.request.BinaryContentCreateRequest;
import com.sprint.mission.discodeit.dto.request.MessageCreateRequest;
import com.sprint.mission.discodeit.dto.request.MessageUpdateRequest;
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
import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
@ResponseBody
@RequestMapping("/api/message")
@Controller
public class MessageController {
    private final MessageService messageService;

    @RequestMapping(path = "/create", method = RequestMethod.POST, consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Message> create(@RequestPart MessageCreateRequest messageCreateRequest,
                                         @RequestPart(value = "attachments", required = false )List<MultipartFile> attachments){
    List <BinaryContentCreateRequest> attachmentRequests = BinaryContentRequestConverter.toRequests(attachments);
    Message createdMessage = messageService.create(messageCreateRequest, attachmentRequests);
    return ResponseEntity.status(HttpStatus.CREATED).body(createdMessage);
    }

    @RequestMapping(path = "/update", method = RequestMethod.PUT)
    public ResponseEntity<Message> update(
            @RequestParam("messageId") UUID messageId,
            @RequestBody MessageUpdateRequest messageUpdateRequest
            ){
        Message updateMessage = messageService.update(messageId,messageUpdateRequest);
        return ResponseEntity.ok(updateMessage);

    }
    @RequestMapping(path = "/findAll", method = RequestMethod.GET)
    public ResponseEntity<List<Message>> findAll(@RequestParam("channelId") UUID channelId){
        List<Message> findMessage = messageService.findAllByChannelId(channelId);
        return ResponseEntity.ok(findMessage);
    }
    @RequestMapping(path = "/delete", method = RequestMethod.DELETE)
    public ResponseEntity<Void> delete(@RequestParam("messageId") UUID messageId){
        messageService.delete(messageId);
        return ResponseEntity.noContent().build();
    }

}