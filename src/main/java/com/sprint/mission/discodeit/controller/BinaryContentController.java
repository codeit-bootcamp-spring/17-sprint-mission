package com.sprint.mission.discodeit.controller;

import com.sprint.mission.discodeit.dto.BinaryContentDto;
import com.sprint.mission.discodeit.service.BinaryContentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/api/binaryContents")
@RequiredArgsConstructor
public class BinaryContentController {
    private final BinaryContentService binaryContentService;


    @RequestMapping(path = "/{binaryId}", method = RequestMethod.GET)
    @ResponseBody
    public BinaryContentDto find(@PathVariable UUID binaryId){
        return binaryContentService.find(binaryId);
    }

    @RequestMapping(method = RequestMethod.GET)
    @ResponseBody
    public List<BinaryContentDto> findAllByIdIn(@RequestParam List<UUID> binaryContentIds){
        return binaryContentService.findAllByIdIn(binaryContentIds);
    }
}
