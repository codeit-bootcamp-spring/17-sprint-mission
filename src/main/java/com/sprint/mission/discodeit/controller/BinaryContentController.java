package com.sprint.mission.discodeit.controller;

import com.sprint.mission.discodeit.entity.BinaryContent;
import com.sprint.mission.discodeit.entity.ReadStatus;
import com.sprint.mission.discodeit.service.BinaryContentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;
import java.util.UUID;

@Controller
// 메서드가 반환한 객체를 화면 이름으로 보지 않고 JSON으로 바꿔 응답 본문에 씁니다.
@ResponseBody

@RequestMapping("/api/binaryContent")
// final 필드를 받는 생성자를 Lombok이 만들고 Spring이 그 생성자로 Service를 넣어 줍니다.
@RequiredArgsConstructor
public class BinaryContentController {
    private final BinaryContentService binaryContentService;
    @RequestMapping(path ="/find", method = RequestMethod.GET)
    public ResponseEntity<BinaryContent> find(@RequestParam UUID binaryContentId)
    {
        BinaryContent binaryContent = binaryContentService.find(binaryContentId);
        return ResponseEntity.ok(binaryContent);
    }
    @RequestMapping(path ="/findAllByIdIn", method = RequestMethod.GET)
    public ResponseEntity<List<BinaryContent>> findAll(@RequestParam List<UUID> binaryContentIds)
    {
        List<BinaryContent> binaryContents = binaryContentService.findAllByIdIn(binaryContentIds);
        return ResponseEntity.ok(binaryContents);
    }

}

