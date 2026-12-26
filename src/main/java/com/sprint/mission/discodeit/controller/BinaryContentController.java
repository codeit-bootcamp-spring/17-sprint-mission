package com.sprint.mission.discodeit.controller;

import com.sprint.mission.discodeit.controller.api.BinaryContentApi;
import com.sprint.mission.discodeit.dto.BinaryContentDto;
import com.sprint.mission.discodeit.entity.BinaryContent;
import com.sprint.mission.discodeit.service.BinaryContentService;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.List;

@RestController
@RequestMapping("/api/binaryContents")
@RequiredArgsConstructor
public class BinaryContentController implements BinaryContentApi {

    private final BinaryContentService binaryContentService;

    //GET /api/binaryContents/{binaryContentId}
    @Override
    @GetMapping("/{binaryContentId}")
    public ResponseEntity<BinaryContentDto> find(
            @PathVariable("binaryContentId") UUID binaryContentId
    ) {
        BinaryContent binaryContent = binaryContentService.find(binaryContentId);

        return ResponseEntity.ok(BinaryContentDto.from(binaryContent));
    }

    //GET /api/binaryContents?binaryContentIds=id1,id2
    @Override
    @GetMapping
    public ResponseEntity<List<BinaryContentDto>> findAllByIdIn(
            @RequestParam("binaryContentIds") List<UUID> binaryContentIds
    ) {
        List<BinaryContentDto> binaryContents =
                binaryContentService.findAllByIdIn(binaryContentIds)
                        .stream()
                        .map(BinaryContentDto::from)
                        .toList();

        return ResponseEntity.ok(binaryContents);
    }
}
