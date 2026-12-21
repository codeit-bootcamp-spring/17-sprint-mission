package com.sprint.mission.discodeit.controller;

import com.sprint.mission.discodeit.dto.ReadStatusCreateRequest;
import com.sprint.mission.discodeit.dto.ReadStatusDto;
import com.sprint.mission.discodeit.service.ReadStatusService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/readStatuses")
@RequiredArgsConstructor
public class ReadStatusController {

    private final ReadStatusService readStatusService;

    @PostMapping
    public ResponseEntity<ReadStatusDto> create(@RequestBody ReadStatusCreateRequest request){
        ReadStatusDto createReadStatus = readStatusService.create(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(createReadStatus);
    }

    @PatchMapping(path = "/{readId}")
    public ResponseEntity<ReadStatusDto> update(@PathVariable UUID readId){
        ReadStatusDto updateReadStatus = readStatusService.update(readId);

        return ResponseEntity.ok(updateReadStatus);
    }

    @GetMapping(path = "/{userId}")
    public ResponseEntity<List<ReadStatusDto>> findAllByUserId(@PathVariable UUID userId){
        List<ReadStatusDto> readStatusDtosList = readStatusService.findAllByUserId(userId);
        return ResponseEntity.ok(readStatusDtosList);
    }
}
