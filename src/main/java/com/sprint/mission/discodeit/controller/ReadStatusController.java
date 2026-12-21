package com.sprint.mission.discodeit.controller;

import com.sprint.mission.discodeit.dto.ReadStatusCreateRequest;
import com.sprint.mission.discodeit.dto.ReadStatusUpdateRequest;
import com.sprint.mission.discodeit.entity.ReadStatus;
import com.sprint.mission.discodeit.service.ReadStatusService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Controller
@RequiredArgsConstructor
public class ReadStatusController {
    private final ReadStatusService readStatusService;

    @RequestMapping(path = "/api/readStatuses", method = RequestMethod.POST)
    @ResponseBody
    public ResponseEntity<ReadStatus> createReadStatus(@RequestBody ReadStatusCreateRequest req){
        ReadStatus readStatus = readStatusService.create(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(readStatus);
    }

    @RequestMapping(path = "/api/readStatuses", method = RequestMethod.PATCH)
    @ResponseBody
    public ResponseEntity<ReadStatus> updateReadStatus(@RequestBody ReadStatusUpdateRequest req){
        readStatusService.update(req);
        ReadStatus readStatus = readStatusService.findByUserIdAndChannelId(req.userId(),req.channelId());
        return ResponseEntity.ok(readStatus);
    }

    @RequestMapping(path = "/api/readStatuses", method = RequestMethod.GET)
    @ResponseBody
    public ResponseEntity<List<ReadStatus>> getReadStatus(@RequestParam UUID userId){
        List<ReadStatus> list = readStatusService.findAllByUserId(userId);
        return ResponseEntity.ok(list);
    }

}
