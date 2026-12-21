package com.sprint.mission.discodeit.controller;

import com.sprint.mission.discodeit.dto.ReadStatusCreateRequest;
import com.sprint.mission.discodeit.dto.ReadStatusUpdateRequest;
import com.sprint.mission.discodeit.entity.ReadStatus;
import com.sprint.mission.discodeit.service.ReadStatusService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "/api/readStatuses")
public class ReadStatusController {
    private final ReadStatusService readStatusService;

    @PostMapping
    public ResponseEntity<ReadStatus> createReadStatus(@RequestBody ReadStatusCreateRequest req){
        ReadStatus readStatus = readStatusService.create(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(readStatus);
    }


    @PatchMapping(path = "/{readStatusId}")
    public ResponseEntity<ReadStatus> updateReadStatus(@RequestBody ReadStatusUpdateRequest req, @PathVariable("readStatusId") UUID readStatusId){
        readStatusService.update(req, readStatusId);
        ReadStatus readStatus = readStatusService.find(readStatusId);
        return ResponseEntity.ok(readStatus);
    }

    @GetMapping
    public ResponseEntity<List<ReadStatus>> getReadStatus(@RequestParam("userId") UUID userId){
        List<ReadStatus> list = readStatusService.findAllByUserId(userId);
        return ResponseEntity.ok(list);
    }

}
