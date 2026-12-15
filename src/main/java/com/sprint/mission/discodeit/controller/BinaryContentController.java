package com.sprint.mission.discodeit.controller;

import com.sprint.mission.discodeit.entity.BinaryContent;
import com.sprint.mission.discodeit.service.BinaryContentService;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.List;

@Controller
@ResponseBody
@RequestMapping("/api/binaryContent")
@RequiredArgsConstructor
public class BinaryContentController {
    private final BinaryContentService binaryContentService;

    //GET /api/binaryContent/find?binaryContentId=...
    @RequestMapping(path = "/find", method = RequestMethod.GET)
    public ResponseEntity<BinaryContent> find(
            @RequestParam("binaryContentId") UUID binaryContentId
    ) {
        BinaryContent binaryContent = binaryContentService.find(binaryContentId);

        return ResponseEntity.ok(binaryContent);
    }

    //GET /api/binaryContent/findAllByIdIn?binaryContentIds=id1,id2
    @RequestMapping(path = "/findAllByIdIn", method = RequestMethod.GET)
    public ResponseEntity<List<BinaryContent>> findAllByIdIn(
            @RequestParam("binaryContentIds") List<UUID> binaryContentIds
    ) {
        List<BinaryContent> binaryContents =
                binaryContentService.findAllByIdIn(binaryContentIds);

        return ResponseEntity.ok(binaryContents);
    }
}
