package com.sprint.mission.discodeit.controller;

import com.sprint.mission.discodeit.controller.api.ReadStatusApi;
import com.sprint.mission.discodeit.dto.ReadStatusCreateRequest;
import com.sprint.mission.discodeit.dto.ReadStatusDto;
import com.sprint.mission.discodeit.dto.ReadStatusUpdateRequest;
import com.sprint.mission.discodeit.service.ReadStatusService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping(path = "/api/readStatuses")
@RequiredArgsConstructor
public class ReadStatusController implements ReadStatusApi {

    private final ReadStatusService readStatusService;

    // ---  POST    /api/readStatuses : Message 읽음 상태 생성 ---
    @PostMapping
    @Override
    public ResponseEntity<ReadStatusDto> create(
            @RequestBody @Valid ReadStatusCreateRequest request
    ) {
        ReadStatusDto readStatusDto = readStatusService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(readStatusDto);
    }

    // ---  GET     /api/readStatuses?userId= : User의 Message 읽음 상태 목록 조회 ---
    @GetMapping
    @Override
    public ResponseEntity<List<ReadStatusDto>> findAllByUserId(
            @RequestParam("userId") UUID userId
    ) {
        List<ReadStatusDto> readStatusDtos = readStatusService.findAllByUserId(userId);
        return ResponseEntity.ok(readStatusDtos);
    }

    // ---  PATCH   /api/readStatuses/{readStatusId} : Message 읽음 상태 수정 ---
    @PatchMapping(path = "/{readStatusId}")
    @Override
    public ResponseEntity<ReadStatusDto> update(
            @PathVariable ("readStatusId") UUID readStatusId,
            @RequestBody @Valid ReadStatusUpdateRequest request
    ) {
        ReadStatusDto readStatusDto = readStatusService.update(readStatusId, request);
        return ResponseEntity.ok(readStatusDto);
    }
}
