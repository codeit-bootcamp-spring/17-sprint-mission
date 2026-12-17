package com.sprint.mission.discodeit.controller;

import com.sprint.mission.discodeit.dto.data.ChannelDto;
import com.sprint.mission.discodeit.dto.request.PrivateChannelCreateRequest;
import com.sprint.mission.discodeit.dto.request.PublicChannelCreateRequest;
import com.sprint.mission.discodeit.dto.request.PublicChannelUpdateRequest;
import com.sprint.mission.discodeit.entity.Channel;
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

    @RequestMapping(path = "/createPublic", method = RequestMethod.POST)
    public ResponseEntity<Channel> createPublic(@RequestBody PublicChannelCreateRequest request) {

        Channel channel = channelService.create(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(channel);
    }

    @RequestMapping(path = "/createPrivate", method = RequestMethod.POST)
    public ResponseEntity<Channel> createPrivate(@RequestBody PrivateChannelCreateRequest request) {
        Channel channel = channelService.create(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(channel);
    }

    @RequestMapping(path = "/findAll", method = RequestMethod.GET)
    public ResponseEntity<List<ChannelDto>> findAll(@RequestParam("userId") UUID userId) {

        return ResponseEntity.ok(channelService.findAllByUserId(userId));
    }

    @RequestMapping(path = "/update", method = RequestMethod.PUT)
    public ResponseEntity<Channel> update(@RequestParam("channelId") UUID channelId, @RequestBody PublicChannelUpdateRequest request) {
        return ResponseEntity.ok(channelService.update(channelId, request));
    }

    @RequestMapping(path = "/delete", method = RequestMethod.DELETE)
    public ResponseEntity<Void> delete(@RequestParam("channelId") UUID channelId) {
        channelService.delete(channelId);

        return ResponseEntity.noContent().build();
    }
}
