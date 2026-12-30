package com.sprint.mission.discodeit.controller;

import com.sprint.mission.discodeit.controller.api.ChannelApi;
import com.sprint.mission.discodeit.dto.ChannelDto;
import com.sprint.mission.discodeit.dto.PrivateChannelCreateRequest;
import com.sprint.mission.discodeit.dto.PublicChannelCreateRequest;
import com.sprint.mission.discodeit.dto.PublicChannelUpdateRequest;
import com.sprint.mission.discodeit.service.ChannelService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping(path = "/api/channels")
@RequiredArgsConstructor
public class ChannelController implements ChannelApi {

    private final ChannelService channelService;

    // ---  POST    /api/channels/public : Public Channel 생성 ---
    @PostMapping(path = "/public")
    @Override
    public ResponseEntity<ChannelDto> createPublic(
            @RequestBody @Valid PublicChannelCreateRequest request
    ) {
        ChannelDto channelDto = channelService.createPublic(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(channelDto);
    }

    // ---  POST    /api/channels/private : Private Channel 생성 ---
    @PostMapping(path = "/private")
    @Override
    public ResponseEntity<ChannelDto> createPrivate(
            @RequestBody @Valid PrivateChannelCreateRequest request
    ) {
        ChannelDto channelDto = channelService.createPrivate(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(channelDto);
    }

    // ---  PATCH   /api/channels/{channelId} : Channel 정보 수정 ---
    @PatchMapping(path = "/{channelId}")
    @Override
    public ResponseEntity<ChannelDto> update(
            @PathVariable ("channelId") UUID channelId,
            @RequestBody @Valid PublicChannelUpdateRequest request
    ) {
        ChannelDto channelDto = channelService.update(channelId, request);
        return ResponseEntity.ok(channelDto);
    }

    // ---  DELETE   /api/channels/{channelId} : Channel 삭제 ---
    @DeleteMapping(path = "/{channelId}")
    @Override
    public ResponseEntity<Void> delete(
            @PathVariable("channelId") UUID channelId
    ) {
        channelService.delete(channelId);
        return ResponseEntity.noContent().build();
    }

    // ---  GET     /api/channels?userId= : User가 참여 중인 Channel 목록 조회 ---
    @GetMapping
    @Override
    public ResponseEntity<List<ChannelDto>> findAll(
            @RequestParam("userId") UUID userId
    ) {
        List<ChannelDto> channelDtos = channelService.findAllByUserId(userId);
        return ResponseEntity.ok(channelDtos);
    }
}
