package com.sprint.mission.discodeit.controller;

import com.sprint.mission.discodeit.dto.BinaryContentRequest;
import com.sprint.mission.discodeit.dto.MessageCreateRequest;
import com.sprint.mission.discodeit.dto.MessageDto;
import com.sprint.mission.discodeit.dto.MessageUpdateRequest;
import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.service.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

///메시지 보내기
/// 수정
/// 삭제
/// 특정 채널의 메시지 조회
@Controller
@RequiredArgsConstructor
public class MessageController {
    private final MessageService messageService;

    @RequestMapping(path = "/api/messages", method = RequestMethod.POST, consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseBody
    public ResponseEntity<MessageDto> createMessage(
            @RequestPart("message") MessageCreateRequest req,
            @RequestPart(value = "attachments", required = false) List<MultipartFile> attachments) throws IOException {
        List<BinaryContentRequest> binaryContentRequests = new ArrayList<>();
        if(attachments != null){
            for (MultipartFile x : attachments) {
                if (x.isEmpty()) continue;
                binaryContentRequests.add(new BinaryContentRequest(x.getOriginalFilename(), x.getContentType(), x.getBytes()));
            }
        }

        MessageDto message = messageService.create(new MessageCreateRequest(req.userId(), req.channelId(), binaryContentRequests, req.text()));
        return ResponseEntity.status(HttpStatus.CREATED).body(message);
    }

    @RequestMapping(path = "/api/messages", method = RequestMethod.PATCH, consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseBody
    public ResponseEntity<MessageDto> updateMessage(
            @RequestPart("message")  MessageUpdateRequest req,
            @RequestPart(value = "attachments", required = false) List<MultipartFile> attachments) throws IOException {
        List<BinaryContentRequest> binaryContentRequests = null;
        if(attachments != null){
            binaryContentRequests = new ArrayList<>();
            for (MultipartFile x : attachments) {
                if (x.isEmpty()) continue;
                binaryContentRequests.add(new BinaryContentRequest(x.getOriginalFilename(), x.getContentType(), x.getBytes()));
            }
        }

        messageService.update(new MessageUpdateRequest(req.messageId(), req.userId(), binaryContentRequests, req.text()));
        MessageDto message = messageService.find(req.messageId());
        return ResponseEntity.ok(message);
    }

    @RequestMapping(path = "/api/messages/{messageId}", method = RequestMethod.DELETE)
    @ResponseBody
    public ResponseEntity<Void> deleteMessage(@PathVariable UUID messageId){
        messageService.delete(messageId);
        return ResponseEntity.noContent().build();
    }


    @RequestMapping(path = "/api/messages", method = RequestMethod.GET)
    @ResponseBody
    public ResponseEntity<List<MessageDto>> getMessageList(@RequestParam UUID channelId){
        List<MessageDto> list = messageService.findAllByChannelId(channelId);

        return ResponseEntity.ok(list);
    }
}
