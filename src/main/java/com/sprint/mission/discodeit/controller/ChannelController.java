package com.sprint.mission.discodeit.controller;

import ch.qos.logback.core.joran.spi.HttpUtil;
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

    @RequestMapping (path="/create/public", method = RequestMethod.POST)
    public ResponseEntity<ChannelDto> createPublic(
            @RequestBody PublicChannelCreateRequest request){

        ChannelDto createdChannel = channelService.createPublic(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdChannel);
    }

    @RequestMapping (path="/create/private", method = RequestMethod.POST)
    public ResponseEntity<ChannelDto> createPrivate(
            @RequestBody PrivateChannelCreateRequest request){

        ChannelDto createdChannel = channelService.createPrivate(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdChannel);
    }

    @RequestMapping(path="/findAllByUserId", method=RequestMethod.GET)
    public ResponseEntity<List<ChannelDto>> findAllByUserId(@RequestParam UUID userId){
        List<ChannelDto>  channels = channelService.findAllByUserId(userId);
        return ResponseEntity.ok(channels);
    }

    @RequestMapping(path="/update/public", method = RequestMethod.PUT)
    public ResponseEntity<ChannelDto> updatePublic(
            @RequestParam UUID channelId, @RequestBody PublicChannelUpdateRequest request
            ){
        ChannelDto channel = channelService.update(channelId, request);
        return ResponseEntity.ok(channel);
    }

    @RequestMapping(path="/delete", method = RequestMethod.DELETE)
    public ResponseEntity<Void> delete(@RequestParam UUID channelId){
        channelService.delete(channelId);
        return ResponseEntity.noContent().build();

    }


}
