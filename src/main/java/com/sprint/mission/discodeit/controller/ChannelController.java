package com.sprint.mission.discodeit.controller;

import com.sprint.mission.discodeit.dto.ChannelDto;
import com.sprint.mission.discodeit.dto.PublicChannelCreateRequest;
import com.sprint.mission.discodeit.dto.PrivateChannelCreateRequest;
import com.sprint.mission.discodeit.dto.PublicChannelUpdateRequest;

import com.sprint.mission.discodeit.service.ChannelService;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.List;

@Controller
@ResponseBody
@RequestMapping("/api/channel")
@RequiredArgsConstructor
public class ChannelController {
    private final ChannelService channelService;

    // POST /api/channel/createPublic
    @RequestMapping(path = "/createPublic", method = RequestMethod.POST)
    public ResponseEntity<ChannelDto> createPublic(
            @RequestBody PublicChannelCreateRequest request
    ) {
        ChannelDto createdChannel = channelService.createPublic(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(createdChannel);
    }

    //POST /api/channel/createPrivate
    @RequestMapping(path = "/createPrivate", method = RequestMethod.POST)
    public ResponseEntity<ChannelDto> createPrivate(
            @RequestBody PrivateChannelCreateRequest request
    ) {
        ChannelDto createdChannel = channelService.createPrivate(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(createdChannel);
    }

    //PUT /api/channel/update?channelId=...
    @RequestMapping(path = "/update", method = RequestMethod.PUT)
    public ResponseEntity<ChannelDto> update(
            @RequestParam("channelId") UUID channelId,
            @RequestBody PublicChannelUpdateRequest request
    ) {
        ChannelDto updatedChannel = channelService.update(channelId, request);

        return ResponseEntity.ok(updatedChannel);
    }

    //DELETE /api/channel/delete?channelId=...
    @RequestMapping(path = "/delete", method = RequestMethod.DELETE)
    public ResponseEntity<Void> delete(
            @RequestParam("channelId") UUID channelId
    ) {
        channelService.delete(channelId);

        return ResponseEntity.noContent().build();
    }

    //GET /api/channel/findAll?userId=....
    @RequestMapping(path = "/findAll", method = RequestMethod.GET)
    public ResponseEntity<List<ChannelDto>> findAll(
            @RequestParam("userId") UUID userId
    ) {
        List<ChannelDto> channels = channelService.findAllByUserId(userId);

        return ResponseEntity.ok(channels);
    }

}
