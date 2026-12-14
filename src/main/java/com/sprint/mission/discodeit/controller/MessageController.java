package com.sprint.mission.discodeit.controller;

import com.sprint.mission.discodeit.dto.MessageCreateRequest;
import com.sprint.mission.discodeit.dto.MessageUpdateRequest;
import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.service.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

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

    @RequestMapping(path = "/api/messages", method = RequestMethod.POST)
    @ResponseBody
    public ResponseEntity<Message> createMessage(@RequestBody MessageCreateRequest req){
        Message message = messageService.create(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(message);
    }

    @RequestMapping(path = "/api/messages", method = RequestMethod.PATCH)
    @ResponseBody
    public ResponseEntity<Message> updateMessage(@RequestBody MessageUpdateRequest req){
        messageService.update(req);
        Message message = messageService.find(req.messageId());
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
    public ResponseEntity<List<Message>> getMessageList(@RequestParam UUID channelId){
        List<Message> list = messageService.findAllByChannelId(channelId);

        return ResponseEntity.ok(list);
    }
}
