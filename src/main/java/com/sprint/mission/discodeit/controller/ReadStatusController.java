package com.sprint.mission.discodeit.controller;

import com.sprint.mission.discodeit.dto.data.ChannelDto;
import com.sprint.mission.discodeit.dto.request.PublicChannelUpdateRequest;
import com.sprint.mission.discodeit.dto.request.ReadStatusCreateRequest;
import com.sprint.mission.discodeit.dto.request.ReadStatusUpdateRequest;
import com.sprint.mission.discodeit.entity.Channel;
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
// 메서드가 반환한 객체를 화면 이름으로 보지 않고 JSON으로 바꿔 응답 본문에 씁니다.
@ResponseBody

@RequestMapping("/api/readstatus")
// final 필드를 받는 생성자를 Lombok이 만들고 Spring이 그 생성자로 Service를 넣어 줍니다.
@RequiredArgsConstructor
public class ReadStatusController {
    private final ReadStatusService readStatusService;

    @RequestMapping(path = "/create", method = RequestMethod.POST)
    public ResponseEntity<ReadStatus> create(@RequestBody ReadStatusCreateRequest request)
    {
        ReadStatus readStatus = readStatusService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(readStatus);
    }
    @RequestMapping(path ="/update", method = RequestMethod.PUT)
    public ResponseEntity<ReadStatus> update(@RequestParam UUID readStatusId, @RequestBody ReadStatusUpdateRequest request)
    {
       ReadStatus readStatusUpdate = readStatusService.update(readStatusId,request);
        return ResponseEntity.ok(readStatusUpdate);
    }
    @RequestMapping(path ="/findAll", method = RequestMethod.GET)
    public ResponseEntity<List<ReadStatus>> findAll(@RequestParam UUID userId)
    {
        List<ReadStatus> readStatusList = readStatusService.findAllByUserId(userId);
        return ResponseEntity.ok(readStatusList);
    }

}
