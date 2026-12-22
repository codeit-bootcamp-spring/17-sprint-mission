package com.sprint.mission.discodeit.controller;

import com.sprint.mission.discodeit.controller.api.BinaryContentApi;
import com.sprint.mission.discodeit.dto.BinaryContentDto;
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


    @GetMapping(path = "/{binaryId}")
    @Override
    public ResponseEntity<BinaryContentDto> find(@PathVariable UUID binaryId){
        BinaryContentDto findBinaryContent = binaryContentService.find(binaryId);

        return ResponseEntity.ok(findBinaryContent);
    }

    @GetMapping
    @Override
    public ResponseEntity<List<BinaryContentDto>> findAllByIdIn(@RequestParam List<UUID> binaryContentIds){
        List<BinaryContentDto> binaryContentDtoList = binaryContentService.findAllByIdIn(binaryContentIds);

        return ResponseEntity.ok(binaryContentDtoList);
    }
}
