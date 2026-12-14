package com.sprint.mission.discodeit.controller;

import com.sprint.mission.discodeit.dto.BinaryContentCreateRequest;
import com.sprint.mission.discodeit.dto.MessageCreateRequest;
import com.sprint.mission.discodeit.dto.MessageDto;
import com.sprint.mission.discodeit.dto.MessageUpdateRequest;
import com.sprint.mission.discodeit.service.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Controller
@RequestMapping("/messages")
@RequiredArgsConstructor
public class MessageController {
    private final MessageService messageService;

    @RequestMapping(method = RequestMethod.POST, consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseBody
    public MessageDto create(
            @RequestPart("messageCreateRequest")MessageCreateRequest request,
            @RequestPart(value = "attachments", required = false) List<MultipartFile> attachments
            ) {
        List<BinaryContentCreateRequest> attachmentRequest = Optional.ofNullable(attachments)
                .orElse(List.of())
                .stream()
                .map(this::toBinaryRequest)
                .flatMap(Optional::stream)
                .toList();

        return messageService.create(request, attachmentRequest);
    }

    @RequestMapping(path = "/{messageId}" , method =  RequestMethod.PUT)
    @ResponseBody
    public MessageDto update(@PathVariable UUID messageId,
                             MessageUpdateRequest request){
        return messageService.update(messageId, request);
    }

    @RequestMapping(path = "/{messageId}", method = RequestMethod.DELETE)
    @ResponseBody
    public void delete(@PathVariable UUID messageId){
        messageService.delete(messageId);
    }

    @RequestMapping(path = "/{channelId}", method = RequestMethod.GET)
    @ResponseBody
    public List<MessageDto> findByChannel(@PathVariable UUID channelId){
        return messageService.findByChannel(channelId);
    }

    private Optional<BinaryContentCreateRequest> toBinaryRequest(MultipartFile file){
            if (file.isEmpty())
                return Optional.empty();

        try {
            return Optional.of(new BinaryContentCreateRequest(
                    file.getOriginalFilename(),
                    file.getContentType(),
                    file.getBytes()
            ));

        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }
}
