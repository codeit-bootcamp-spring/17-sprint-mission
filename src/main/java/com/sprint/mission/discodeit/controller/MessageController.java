package com.sprint.mission.discodeit.controller;

import com.sprint.mission.discodeit.controller.api.MessageApi;
import com.sprint.mission.discodeit.dto.*;
import com.sprint.mission.discodeit.service.MessageService;
import com.sprint.mission.discodeit.util.BinaryRequestHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
public class MessageController implements MessageApi {
    private final MessageService messageService;
    private final BinaryRequestHelper binaryRequestHelper;


    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Override
    public ResponseEntity<MessageDto> create(
            @RequestPart("messageCreateRequest")MessageCreateRequest request,
            @RequestPart(value = "attachments", required = false) List<MultipartFile> attachments
            ) {
        List<BinaryContentCreateRequest> attachmentRequest = Optional.ofNullable(attachments)
                .orElse(List.of())
                .stream()
                .map(binaryRequestHelper::toBinaryRequest)
                .flatMap(Optional::stream)
                .toList();

        MessageDto createMessage = messageService.create(request, attachmentRequest);

        return ResponseEntity.status(HttpStatus.CREATED).body(createMessage);
    }

    @PatchMapping(path = "/{messageId}")
    @Override
    public ResponseEntity<MessageDto> update(@PathVariable UUID messageId,
                              @RequestBody MessageUpdateRequest request){

        MessageDto updateMessage = messageService.update(messageId, request);

        return ResponseEntity.ok(updateMessage);
    }

    @DeleteMapping(path = "/{messageId}")
    @Override
    public ResponseEntity<Void> delete(@PathVariable UUID messageId){
        messageService.delete(messageId);

        return ResponseEntity.noContent().build();
    }

    @GetMapping
    @Override
    public ResponseEntity<List<MessageDto>> findByChannel(@RequestParam UUID channelId){
        List<MessageDto> messageList = messageService.findByChannel(channelId);

        return ResponseEntity.ok(messageList);
    }

}
