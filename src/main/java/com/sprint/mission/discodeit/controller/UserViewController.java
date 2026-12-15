package com.sprint.mission.discodeit.controller;


import com.sprint.mission.discodeit.dto.UserDto;
import com.sprint.mission.discodeit.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import java.util.List;

@Controller
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserViewController {

    public final UserService userService;

    @RequestMapping(path = "/findAll", method = RequestMethod.GET)
    ResponseEntity<List<UserDto>> findAll() {
        List<UserDto> users = userService.findByAll();

        return ResponseEntity.ok(users);
    }
}
