package com.sprint.mission.discodeit.controller;

import com.sprint.mission.discodeit.dto.ReadStatusCreateRequest;
import com.sprint.mission.discodeit.dto.ReadStatusDto;
import com.sprint.mission.discodeit.service.ReadStatusService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/api/readStatuses")
@RequiredArgsConstructor
public class ReadStatusController {

    private final ReadStatusService readStatusService;

    @RequestMapping(method = RequestMethod.POST)
    @ResponseStatus(HttpStatus.CREATED)
    @ResponseBody
    public ReadStatusDto create(@RequestBody ReadStatusCreateRequest request){
        return readStatusService.create(request);
    }

    @RequestMapping(path = "/{readId}", method = RequestMethod.PUT)
    @ResponseBody
    public ReadStatusDto update(@PathVariable UUID readId){
        return readStatusService.update(readId);
    }

    @RequestMapping(path = "/{userId}", method = RequestMethod.GET)
    @ResponseBody
    public List<ReadStatusDto> findAllByUserId(@PathVariable UUID userId){
        return readStatusService.findAllByUserId(userId);
    }
}
