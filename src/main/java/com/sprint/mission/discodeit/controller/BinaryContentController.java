package com.sprint.mission.discodeit.controller;


import com.sprint.mission.discodeit.entity.BinaryContent;
import com.sprint.mission.discodeit.service.BinaryContentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Controller
@RequiredArgsConstructor
public class BinaryContentController {
    private final BinaryContentService binaryContentService;

    @RequestMapping(path = "/api/binaryContents/{binaryContentId}", method = RequestMethod.GET)
    @ResponseBody
    public ResponseEntity<BinaryContent> getBinaryContent(@PathVariable UUID binaryContentId){
        BinaryContent content = binaryContentService.find(binaryContentId);
        return ResponseEntity.ok(content);
    }

    @RequestMapping(path = "/api/binaryContents", method = RequestMethod.GET)
    @ResponseBody
    public ResponseEntity<List<BinaryContent>> getBinaryContents(@RequestParam List<UUID> ids){
        List<BinaryContent> contents = binaryContentService.findAllByIdIn(ids);
        return ResponseEntity.ok(contents);
    }

    @RequestMapping(path = "/api/binaryContent/find", method = RequestMethod.GET)
    @ResponseBody
    public ResponseEntity<BinaryContent> getBinaryContentMission(@RequestParam UUID binaryContentId){
        BinaryContent content = binaryContentService.find(binaryContentId);
        return ResponseEntity.ok(content);
    }
}
