package com.sprint.mission.discodeit.controller;

import com.sprint.mission.discodeit.dto.ReadStatusCreateRequest;
import com.sprint.mission.discodeit.dto.ReadStatusDto;
import com.sprint.mission.discodeit.dto.ReadStatusUpdateRequest;
import com.sprint.mission.discodeit.service.ReadStatusService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Controller
@ResponseBody
@RequestMapping(path = "/api/readStatus")
@RequiredArgsConstructor
public class ReadStatusController {

    private final ReadStatusService readStatusService;

    /// 특정채널의 메시지 수신 정보 생성
    @RequestMapping(path = "/create", method = RequestMethod.POST)
    public ResponseEntity<ReadStatusDto> create(
            @RequestBody @Valid ReadStatusCreateRequest request
    ) {
        ReadStatusDto readStatusDto = readStatusService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(readStatusDto);
    }

    /// 특정 채널의 메시지 수신 정보 수정
    @RequestMapping(path = "/update", method = RequestMethod.PUT)
    public ResponseEntity<ReadStatusDto> update(
            @RequestParam("readStatusId") UUID readStatusId,
            @RequestBody @Valid ReadStatusUpdateRequest request
    ) {
        ReadStatusDto readStatusDto = readStatusService.update(readStatusId, request);
        return ResponseEntity.ok(readStatusDto);
    }

    /// 특정 사용자의 메시지 수신 정보 조회
    @RequestMapping(path = "/findAllByUserId", method = RequestMethod.GET)
    public ResponseEntity<List<ReadStatusDto>> findAllByUserId(
            @RequestParam("userId") UUID userId
    ) {
        List<ReadStatusDto> readStatusDtos = readStatusService.findAllByUserId(userId);
        return ResponseEntity.ok(readStatusDtos);
    }
}
