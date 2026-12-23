package com.sprint.mission.discodeit.controller;

import com.sprint.mission.discodeit.dto.data.ChannelDto;
import com.sprint.mission.discodeit.dto.request.PrivateChannelCreateRequest;
import com.sprint.mission.discodeit.dto.request.PublicChannelCreateRequest;
import com.sprint.mission.discodeit.dto.request.PublicChannelUpdateRequest;
import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.service.ChannelService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.awt.*;
import java.util.List;
import java.util.UUID;

// 요청을 받는 클래스라는 표시입니다. Spring이 Bean으로 등록하고 요청 주소와 메서드를 연결합니다.
@Controller
// 메서드가 반환한 객체를 화면 이름으로 보지 않고 JSON으로 바꿔 응답 본문에 씁니다.
@ResponseBody

@RequestMapping("/api/channel")
// final 필드를 받는 생성자를 Lombok이 만들고 Spring이 그 생성자로 Service를 넣어 줍니다.
@RequiredArgsConstructor
public class ChannelController {
    private final ChannelService channelService;

    @RequestMapping(path ="/createPublic", method = RequestMethod.POST)
    public ResponseEntity<Channel> create(@RequestBody PublicChannelCreateRequest request)
    {
        Channel publicCreatedChannel = channelService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(publicCreatedChannel);
    }
    @RequestMapping(path ="/createPrivate", method = RequestMethod.POST)
    public ResponseEntity<Channel> create(@RequestBody PrivateChannelCreateRequest request)
    {
        Channel privateCreatedChannel = channelService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(privateCreatedChannel);
    }
    @RequestMapping(path ="/update", method = RequestMethod.PUT)
    public ResponseEntity<Channel> update(@RequestParam UUID channelId, @RequestBody PublicChannelUpdateRequest request)
    {
        Channel channelUpdate = channelService.update(channelId,request);
        return ResponseEntity.ok(channelUpdate);
    }
    @RequestMapping(path ="/delete", method = RequestMethod.DELETE)
    public ResponseEntity<Void> delete(@RequestParam UUID channelId)
    {
        channelService.delete(channelId);
        return ResponseEntity.noContent().build();
    }
    @RequestMapping(path ="/findAll", method = RequestMethod.GET)
    public ResponseEntity<List<ChannelDto>> findAll(@RequestParam UUID userId)
    {
        List<ChannelDto> channelList = channelService.findAllByUserId(userId);
        return ResponseEntity.ok(channelList);
    }

}
