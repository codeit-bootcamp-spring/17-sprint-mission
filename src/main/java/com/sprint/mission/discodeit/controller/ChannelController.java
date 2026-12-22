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

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/channels")
@RequiredArgsConstructor
public class ChannelController implements ChannelApi {
    private final ChannelService channelService;

    // POST /api/channels/public

    @PostMapping(path = "/public")
    @Override
    public ResponseEntity<ChannelDto> createPublic(
            @RequestBody PublicChannelCreateRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(channelService.createPublic(request));
    }

    // POST /api/channels/private
    @PostMapping(path = "/private")
    @Override
    public ResponseEntity<ChannelDto> createPrivate(
            @RequestBody PrivateChannelCreateRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(channelService.createPrivate(request));
        //비공개 채널은 이름을 저장하지 않음
    }

    // GET /api/channels
    @GetMapping
    @Override
    public ResponseEntity<List<ChannelDto>> findAll(
            @RequestParam("userId") UUID userId
    ) {
        return ResponseEntity.ok(channelService.findAllByUserId(userId));
    }

    // PATCH /api/channels/{channelId}
    @PatchMapping(path = "/{channelId}")
    @Override
    public ResponseEntity<ChannelDto> update(
            @PathVariable("channelId") UUID channelId,
            @RequestBody PublicChannelUpdateRequest request
            ) {
        return ResponseEntity.ok(channelService.update(channelId, request));
    }

    // DELETE /api/channels/{channelId}
    @DeleteMapping(path = "/{channelId}")
    @Override
    public ResponseEntity<Void> delete(
            @PathVariable("channelId") UUID channelId
    ) {
        channelService.delete(channelId);
        return ResponseEntity.noContent().build(); //돌려줄 내용이 없으므로 본문없이 204 no Content로 응답
    }
}

