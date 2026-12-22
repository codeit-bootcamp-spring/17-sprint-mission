package com.sprint.mission.discodeit.controller;

import com.sprint.mission.discodeit.controller.api.ChannelApi;
import com.sprint.mission.discodeit.dto.*;
import com.sprint.mission.discodeit.service.ChannelService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/// 공개채널 생성
/// 비공개채널 생성
/// 공개채널 정보수정
/// 채널 삭제
/// 특정 사용자의 채널 목록 조회
///
@RestController
@RequiredArgsConstructor
@RequestMapping(path = "/api/channels")
public class ChannelController implements ChannelApi {
    private final ChannelService channelService;

    @PostMapping(path = "/public")
    @Override
    public ResponseEntity<ChannelDto> create(@RequestBody PublicChannelCreateRequest req) {
        ChannelDto channel = channelService.createPublic(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(channel);
    }

    @PostMapping(path = "/private")
    @Override
    public ResponseEntity<ChannelDto> create(@RequestBody PrivateChannelCreateRequest req) {
        ChannelDto channel = channelService.createPrivate(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(channel);
    }

    @PatchMapping(path = "/{channelId}")
    @Override
    public ResponseEntity<ChannelDto> update(@PathVariable("channelId") UUID channelId, @RequestBody PublicChannelUpdateRequest req){
        channelService.update(req, channelId);
        ChannelDto channel = channelService.find(channelId);
        return ResponseEntity.ok(channel);
    }

    @DeleteMapping(path = "/{channelId}")
    @Override
    public ResponseEntity<Void> delete(@PathVariable("channelId") UUID channelId){
        channelService.delete(channelId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    @Override
    public ResponseEntity<List<ChannelDto>> findAll (@RequestParam("userId") UUID userId){
        List<ChannelDto> list = channelService.findAllByUserId(userId);
        return ResponseEntity.ok(list);
    }

}
