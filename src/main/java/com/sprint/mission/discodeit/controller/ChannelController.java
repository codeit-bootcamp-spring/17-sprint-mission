package com.sprint.mission.discodeit.controller;

import com.sprint.mission.discodeit.dto.ChannelDto;
import com.sprint.mission.discodeit.dto.PrivateChannelCreateRequest;
import com.sprint.mission.discodeit.dto.PublicChannelCreateRequest;
import com.sprint.mission.discodeit.dto.PublicChannelUpdateRequest;
import com.sprint.mission.discodeit.service.ChannelService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/api/channels")
@RequiredArgsConstructor
public class ChannelController {

    private final ChannelService channelService;

    @RequestMapping(path = "/public", method = RequestMethod.POST)
    @ResponseStatus(HttpStatus.CREATED)
    @ResponseBody
    public ChannelDto createPublic(@RequestBody PublicChannelCreateRequest request){
        return channelService.createPublic(request);
    }

    @RequestMapping(path = "/private", method = RequestMethod.POST)
    @ResponseStatus(HttpStatus.CREATED)
    @ResponseBody
    public ChannelDto createPrivate(@RequestBody PrivateChannelCreateRequest request){
        return channelService.createPrivate(request);
    }

    @RequestMapping(path = "/{channelId}", method = RequestMethod.PUT)
    @ResponseBody
    public ChannelDto update(@PathVariable UUID channelId,
            @RequestBody PublicChannelUpdateRequest request) {
        return channelService.update(channelId, request);
    }

    @RequestMapping(path = "/{channelId}", method = RequestMethod.DELETE)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @ResponseBody
    public void delete(@PathVariable UUID channelId) {
        channelService.delete(channelId);
    }

    @RequestMapping(path = "/{userId}", method = RequestMethod.GET)
    @ResponseBody
    public List<ChannelDto> findAllByUserId(@PathVariable UUID userId) {
        return channelService.findAllByUserId(userId);
    }
}
