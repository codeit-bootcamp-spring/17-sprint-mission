package com.sprint.mission.discodeit.controller;

import com.sprint.mission.discodeit.controller.api.BinaryContentApi;
import com.sprint.mission.discodeit.entity.BinaryContent;
import com.sprint.mission.discodeit.service.BinaryContentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/binaryContents")
@RequiredArgsConstructor
public class BinaryContentController implements BinaryContentApi {
    private final BinaryContentService binaryContentService;

    // GET /api/binaryContents/{binaryContentId}
    @GetMapping(path = "/{binaryContentId}")
    @Override
    public ResponseEntity<BinaryContent> find(
            @PathVariable("binaryContentId") UUID binaryContentId
    ) {
        return ResponseEntity.ok(binaryContentService.find(binaryContentId));
    }

    // GET /api/binaryContents?binaryContentIds
    @GetMapping
    @Override
    public ResponseEntity<List<BinaryContent>> findAllByIdIn(
            @RequestParam("binaryContentIds") List<UUID> binaryContentIds
    ) {
        return ResponseEntity.ok(binaryContentService.findAllByIdIn(binaryContentIds));
    }
}
