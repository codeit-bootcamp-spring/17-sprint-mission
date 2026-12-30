package com.sprint.mission.discodeit.controller;

import com.sprint.mission.discodeit.controller.api.BinaryContentApi;
import com.sprint.mission.discodeit.dto.BinaryContentDto;
import com.sprint.mission.discodeit.service.BinaryContentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping(path = "/api/binaryContents")
@RequiredArgsConstructor
public class BinaryContentController implements BinaryContentApi {

    private final BinaryContentService binaryContentService;

    // ---  GET     /api/binaryContents/{binaryContentId} : 첨부 파일 조회 ---
    @GetMapping(path = "/{binaryContentId}")
    @Override
    public ResponseEntity<BinaryContentDto> find(
            @PathVariable("binaryContentId") UUID binaryContentId
    ) {
        BinaryContentDto binaryContentDto = binaryContentService.find(binaryContentId);
        return ResponseEntity.ok(binaryContentDto);
    }

    // ---  GET     /api/binaryContents?binaryContentIds= : 여러 첨부 파일 조회 ---
    @GetMapping
    @Override
    public ResponseEntity<List<BinaryContentDto>> findAllByIdIn(
            @RequestParam("binaryContentIds") List<UUID> binaryContentIds
    ) {
        List<BinaryContentDto> binaryContentDtos = binaryContentService.findAllByIdIn(binaryContentIds);
        return ResponseEntity.ok(binaryContentDtos);
    }
}
