package com.sprint.mission.discodeit.controller;

import com.sprint.mission.discodeit.dto.*;
import com.sprint.mission.discodeit.service.ChannelService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;
import java.util.UUID;

// 요청받는 클래스
@Controller
//반환한 객체 이름을 json으로 변경
@ResponseBody
//이 클래스의 모든 주소 앞 설정
@RequestMapping("/api/channel")
// final 필드 -> lombok 생성자 생성 -> lombok 생성자로 spring이 service를 현재 클래스 안에 넣어줌
@RequiredArgsConstructor
public class ChannelController {
    private final ChannelService channelService;

    @RequestMapping(path = "/createPublic", method = RequestMethod.POST)
    public ResponseEntity<ChannelDto> createPublic(@RequestBody PublicChannelCreateRequest request) {
        ChannelDto createdChannel = channelService.createPublic(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdChannel);
    }

    @RequestMapping(path = "/createPrivate", method = RequestMethod.POST)
    public ResponseEntity<ChannelDto> createPrivate(@RequestBody PrivateChannelCreateRequest request) {
        ChannelDto createdChannel = channelService.createPrivate(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdChannel);
    }
    @RequestMapping(path = "/update", method = RequestMethod.PUT)
    public ResponseEntity<ChannelDto> update(
            @RequestParam("channelId") UUID channelId,
            @RequestBody PublicChannelUpdateRequest request
    ){
        ChannelDto updatedChannel = channelService.update(channelId, request);
        return ResponseEntity.ok(updatedChannel);

    }

    @RequestMapping(path = "/delete", method = RequestMethod.DELETE)
    public ResponseEntity<Void> delete(@RequestParam("channelId") UUID channelId){
        channelService.delete(channelId);
        return ResponseEntity.noContent().build();
    }

    @RequestMapping(path = "/findAll", method = RequestMethod.GET)
    public ResponseEntity<List<ChannelDto>> findAll(@RequestParam("userId") UUID userId){
        List<ChannelDto> channels = channelService.findAllByUserId(userId);
        return ResponseEntity.ok(channels);
    }
}
