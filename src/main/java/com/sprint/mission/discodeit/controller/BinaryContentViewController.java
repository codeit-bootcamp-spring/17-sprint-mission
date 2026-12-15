package com.sprint.mission.discodeit.controller;


import com.sprint.mission.discodeit.dto.BinaryContentDto;
import com.sprint.mission.discodeit.entity.BinaryContent;
import com.sprint.mission.discodeit.service.BinaryContentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.UUID;

@Controller
@RequestMapping("/api/binaryContent")
@RequiredArgsConstructor
public class BinaryContentViewController {

    private final BinaryContentService binaryContentService;


    @RequestMapping(path = "/find", method = RequestMethod.GET)
    public ResponseEntity<BinaryContentDto> find(@RequestParam UUID binaryContentId){
        return ResponseEntity.ok(binaryContentService.find(binaryContentId));
    }
}
