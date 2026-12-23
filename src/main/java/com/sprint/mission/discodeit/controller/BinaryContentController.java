package com.sprint.mission.discodeit.controller;

import com.sprint.mission.discodeit.dto.BinaryContentDto;
import com.sprint.mission.discodeit.service.BinaryContentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;
import java.util.UUID;

@Controller
@ResponseBody
@RequestMapping(path = "/api/binaryContent")
@RequiredArgsConstructor
public class BinaryContentController {

    private final BinaryContentService binaryContentService;

    /// 바이너리 파일 1개 조회
    @RequestMapping(path = "/find", method = RequestMethod.GET)
    public ResponseEntity<BinaryContentDto> find(
            @RequestParam("binaryContentId") UUID binaryContentId
    ) {
        BinaryContentDto binaryContentDto = binaryContentService.find(binaryContentId);
        return ResponseEntity.ok(binaryContentDto);
    }

    /// 바이너리 파일 여러개 조회
    @RequestMapping(path = "/findAllByIdIn", method = RequestMethod.GET)
    public ResponseEntity<List<BinaryContentDto>> findAllByIdIn(
            @RequestParam("binaryContentIds") List<UUID> binaryContentIds
    ) {
        List<BinaryContentDto> binaryContentDtos = binaryContentService.findAllByIdIn(binaryContentIds);
        return ResponseEntity.ok(binaryContentDtos);
    }
}
