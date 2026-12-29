package com.sprint.mission.discodeit.controller;

import com.sprint.mission.discodeit.controller.api.ChannelApi;
import com.sprint.mission.discodeit.dto.ChannelDto;
import com.sprint.mission.discodeit.dto.PrivateChannelCreateRequest;
import com.sprint.mission.discodeit.dto.PublicChannelCreateRequest;
import com.sprint.mission.discodeit.dto.PublicChannelUpdateRequest;
import com.sprint.mission.discodeit.service.ChannelService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/channels")
@RequiredArgsConstructor
public class ChannelController implements ChannelApi {

    private final ChannelService channelService;

    @PostMapping(path = "/public")
    @Override
    public ResponseEntity<ChannelDto> createPublic(@RequestBody PublicChannelCreateRequest request){

        ChannelDto createPublicChannel =  channelService.createPublic(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(createPublicChannel);
    }

    @PostMapping(path = "/private")
    @Override
    public ResponseEntity<ChannelDto> createPrivate(@RequestBody PrivateChannelCreateRequest request){
        ChannelDto createPrivateChannel =  channelService.createPrivate(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(createPrivateChannel);
    }

    @PatchMapping(path = "/{channelId}")
    @Override
    public ResponseEntity<ChannelDto> update(@PathVariable UUID channelId,
            @RequestBody PublicChannelUpdateRequest request) {
        ChannelDto updateChannel = channelService.update(channelId, request);

        return ResponseEntity.ok(updateChannel);
    }

    @DeleteMapping(path = "/{channelId}")
    @Override
    public ResponseEntity<Void> delete(@PathVariable UUID channelId) {
        channelService.delete(channelId);

        return ResponseEntity.noContent().build();
    }

    @GetMapping
    @Override
    public ResponseEntity<List<ChannelDto>> findAllByUserId(@RequestParam UUID userId) {
        List<ChannelDto> channelListByUserId = channelService.findAllByUserId(userId);

        return ResponseEntity.ok(channelListByUserId);
    }
}
