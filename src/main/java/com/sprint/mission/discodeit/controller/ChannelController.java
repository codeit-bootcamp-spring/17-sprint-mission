package com.sprint.mission.discodeit.controller;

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

@Controller
@ResponseBody
@RequestMapping("/api/channel")
@RequiredArgsConstructor
public class ChannelController {
    private final ChannelService channelService;

    //채널 목록 조회는 특정 사용자가 볼 수 있는 채널만 돌려주므로 userId를 쿼리 파라미터로 받습니다
    @RequestMapping(path = "findAll", method = RequestMethod.GET)
    public ResponseEntity<List<ChannelDto>> findAll(
            @RequestParam("userId") UUID userId
    ) {
        return ResponseEntity.ok(channelService.findAllByUserId(userId));
    }

    @RequestMapping(path = "/createPublic", method = RequestMethod.POST)
    public ResponseEntity<ChannelDto> createPublic(
            @RequestBody PublicChannelCreateRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(channelService.createPublic(request));
    }

    @RequestMapping(path = "createPrivate", method = RequestMethod.POST)
    public ResponseEntity<ChannelDto> createPrivate(
            @RequestBody PrivateChannelCreateRequest request
            ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(channelService.createPrivate(request));
        //비공개 채널은 이름을 저장하지 않음
    }

    @RequestMapping(path = "/update", method = RequestMethod.PUT)
    public ResponseEntity<ChannelDto> update(
            @RequestParam("channelId") UUID channelId,
            @RequestBody PublicChannelUpdateRequest request
            ) {
        return ResponseEntity.ok(channelService.update(channelId, request));
    }
    @RequestMapping(path = "/delete", method = RequestMethod.DELETE)
    public ResponseEntity<Void> delete(
            @RequestParam("channelId") UUID channelId
    ) {
        channelService.delete(channelId);
        return ResponseEntity.noContent().build(); //돌려줄 내용이 없으므로 본문없이 204 no Content로 응답
    }
}

