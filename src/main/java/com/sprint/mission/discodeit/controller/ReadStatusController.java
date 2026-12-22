package com.sprint.mission.discodeit.controller;

import com.sprint.mission.discodeit.controller.api.ReadStatusApi;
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
@RequestMapping("/api/readStatuses")
@RequiredArgsConstructor
public class ReadStatusController implements ReadStatusApi {
    private final ReadStatusService readStatusService;

    // POST /api/readStatuses
    @PostMapping
    @Override
    public ResponseEntity<ReadStatus> create(
            @RequestBody ReadStatusCreateRequest request //UUID userId, UUID channelId, Instant lastReadAt
            ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(readStatusService.create(request));
    }

    // PATCH /api/readStatuses/{readStatusId}
    @PatchMapping(path = "/{readStatusId}")
    @Override
    public ResponseEntity<ReadStatus> update(
            @PathVariable("readStatusId") UUID readStatusId,
            @RequestBody ReadStatusUpdateRequest request
            ) {
        return ResponseEntity.ok(readStatusService.update(readStatusId, request));
    }

    // GET /api/readStatuses?userId
    @GetMapping
    @Override
    public ResponseEntity<List<ReadStatus>> findAllByUserId(
            @RequestParam("userId") UUID userId
    ) {
        return ResponseEntity.ok(readStatusService.findAllByUserId(userId));
    }

}
