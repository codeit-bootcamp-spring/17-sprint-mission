package com.sprint.mission.discodeit.controller;

import com.sprint.mission.discodeit.controller.api.ChannelApi;
import com.sprint.mission.discodeit.dto.ChannelDto;
import com.sprint.mission.discodeit.dto.PublicChannelCreateRequest;
import com.sprint.mission.discodeit.dto.PrivateChannelCreateRequest;
import com.sprint.mission.discodeit.dto.PublicChannelUpdateRequest;

import com.sprint.mission.discodeit.service.ChannelService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.List;

@RestController
@RequestMapping("/api/channels")
@RequiredArgsConstructor
public class ChannelController implements ChannelApi {

    private final ChannelService channelService;

    // POST /api/channels/public
    @Override
    @PostMapping("/public")
    public ResponseEntity<ChannelDto> createPublic(
            @RequestBody PublicChannelCreateRequest request
    ) {
        ChannelDto createdChannel = channelService.createPublic(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(createdChannel);
    }

    //POST /api/channels/private
    @Override
    @PostMapping("/private")
    public ResponseEntity<ChannelDto> createPrivate(
            @RequestBody PrivateChannelCreateRequest request
    ) {
        ChannelDto createdChannel = channelService.createPrivate(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(createdChannel);
    }

    //PATCH /api/channels/{channelId}
    @Override
    @PatchMapping("/{channelId}")
    public ResponseEntity<ChannelDto> update(
            @PathVariable("channelId") UUID channelId,
            @RequestBody PublicChannelUpdateRequest request
    ) {
        ChannelDto updatedChannel = channelService.update(channelId, request);

        return ResponseEntity.ok(updatedChannel);
    }

    //DELETE /api/channels/{channelId}
    @Override
    @DeleteMapping("/{channelId}")
    public ResponseEntity<Void> delete(
            @PathVariable("channelId") UUID channelId
    ) {
        channelService.delete(channelId);

        return ResponseEntity.noContent().build();
    }

    //GET /api/channels?userId=...
    @Override
    @GetMapping
    public ResponseEntity<List<ChannelDto>> findAll(
            @RequestParam("userId") UUID userId
    ) {
        List<ChannelDto> channels = channelService.findAllByUserId(userId);

        return ResponseEntity.ok(channels);
    }

}
