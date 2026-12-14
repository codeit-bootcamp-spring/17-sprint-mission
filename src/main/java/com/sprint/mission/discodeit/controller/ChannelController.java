package com.sprint.mission.discodeit.controller;

import com.sprint.mission.discodeit.dto.*;
import com.sprint.mission.discodeit.service.ChannelService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/// 공개채널 생성
/// 비공개채널 생성
/// 공개채널 정보수정
/// 채널 삭제
/// 특정 사용자의 채널 목록 조회
///
@Controller
@RequiredArgsConstructor
public class ChannelController {
    private final ChannelService channelService;

    @RequestMapping(path = "/api/channels/public", method = RequestMethod.POST)
    @ResponseBody
    public ResponseEntity<ChannelDto> createPublicChannel(@RequestBody PublicChannelCreateRequest req) {
        ChannelDto channel = channelService.createPublic(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(channel);
    }

    @RequestMapping(path = "/api/channels/private", method = RequestMethod.POST)
    @ResponseBody
    public ResponseEntity<ChannelDto> createPrivateChannel(@RequestBody PrivateChannelCreateRequest req) {
        ChannelDto channel = channelService.createPrivate(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(channel);
    }

    @RequestMapping(path = "/api/channels", method = RequestMethod.PATCH)
    @ResponseBody
    public ResponseEntity<ChannelDto> updateChannel(@RequestBody ChannelUpdateRequest req){
        channelService.update(req);
        ChannelDto channel = channelService.find(req.channelId());
        return ResponseEntity.ok(channel);
    }

    @RequestMapping(path = "/api/channels/{channelId}", method = RequestMethod.DELETE)
    @ResponseBody
    public ResponseEntity<Void> deleteChannel(@PathVariable UUID channelId){
        channelService.delete(channelId);
        return ResponseEntity.noContent().build();
    }

    @RequestMapping(path = "/api/channels", method = RequestMethod.GET)
    @ResponseBody
    public ResponseEntity<List<ChannelDto>> getChannelList (@RequestParam UUID userId){
        List<ChannelDto> list = channelService.findAllByUserId(userId);
        return ResponseEntity.ok(list);
    }


}
