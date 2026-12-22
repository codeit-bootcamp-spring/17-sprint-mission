package com.sprint.mission.discodeit.controller;


import com.sprint.mission.discodeit.repository.*;
import io.swagger.v3.oas.annotations.Hidden;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/dev")
@ConditionalOnProperty(name = "discodeit.dev-api.enabled", havingValue = "true")
@Hidden
public class DevController {
    private final UserRepository userRepository;
    private final ChannelRepository channelRepository;
    private final MessageRepository messageRepository;
    private final ReadStatusRepository readStatusRepository;
    private final BinaryContentRepository binaryContentRepository;
    private final UserStatusRepository userStatusRepository;

    @PostMapping("/reset")
    public ResponseEntity<Void> reset(){
        userRepository.deleteAll();
        channelRepository.deleteAll();
        messageRepository.deleteAll();
        readStatusRepository.deleteAll();
        binaryContentRepository.deleteAll();
        userStatusRepository.deleteAll();
        return ResponseEntity.noContent().build();
    }
}
