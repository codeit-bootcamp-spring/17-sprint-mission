package com.sprint.mission.discodeit.controller;

import com.sprint.mission.discodeit.dto.ChannelDto;
import com.sprint.mission.discodeit.dto.PrivateChannelCreateRequest;
import com.sprint.mission.discodeit.dto.PublicChannelCreateRequest;
import com.sprint.mission.discodeit.dto.PublicChannelUpdateRequest;
import com.sprint.mission.discodeit.service.ChannelService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Controller
@ResponseBody
@RequestMapping(path = "/api/channel")
@RequiredArgsConstructor
public class ChannelController {

    private final ChannelService channelService;

    @RequestMapping(path = "/createPublic", method = RequestMethod.POST)
    public ResponseEntity<ChannelDto> createPublic(
            @RequestBody @Valid PublicChannelCreateRequest request
    ) {
        ChannelDto channelDto = channelService.createPublic(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(channelDto);
    }

    @RequestMapping(path = "/createPrivate", method = RequestMethod.POST)
    public ResponseEntity<ChannelDto> createPrivate(
            @RequestBody @Valid PrivateChannelCreateRequest request
    ) {
        ChannelDto channelDto = channelService.createPrivate(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(channelDto);
    }

    @RequestMapping(path = "/update", method = RequestMethod.PUT)
    public ResponseEntity<ChannelDto> update(
            @RequestParam("channelId") UUID channelId,
            @RequestBody @Valid PublicChannelUpdateRequest request
    ) {
        ChannelDto channelDto = channelService.update(channelId, request);
        return ResponseEntity.ok(channelDto);
    }

    @RequestMapping(path = "/delete", method = RequestMethod.DELETE)
    public ResponseEntity<Void> delete(
            @RequestParam("channelId") UUID channelId
    ) {
        channelService.delete(channelId);
        return ResponseEntity.noContent().build();
    }

    @RequestMapping(path = "/findAll", method = RequestMethod.GET)
    public ResponseEntity<List<ChannelDto>> findAll(
            @RequestParam("userId") UUID userId
    ) {
        List<ChannelDto> channelDtos = channelService.findAllByUserId(userId);
        return ResponseEntity.ok(channelDtos);
    }
}
