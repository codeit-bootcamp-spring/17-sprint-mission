package com.sprint.mission.discodeit.controller;

import com.sprint.mission.discodeit.dto.ChannelDto;
import com.sprint.mission.discodeit.dto.PrivateChannelCreateRequest;
import com.sprint.mission.discodeit.dto.PublicChannelCreateRequest;
import com.sprint.mission.discodeit.service.ChannelService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequestMapping("/channels")
@RequiredArgsConstructor
public class ChannelController {

    private final ChannelService channelService;

    @RequestMapping(path = "/public", method = RequestMethod.POST)
    @ResponseBody
    public ChannelDto createPublic(@RequestBody PublicChannelCreateRequest request){
        return channelService.createPublic(request);
    }

    @RequestMapping(path = "/private", method = RequestMethod.POST)
    @ResponseBody
    public ChannelDto createPrivate(@RequestBody PrivateChannelCreateRequest request){
        return channelService.createPrivate(request);
    }
}
