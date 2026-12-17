package com.sprint.mission.discodeit.controller;

import com.sprint.mission.discodeit.dto.data.UserDto;
import com.sprint.mission.discodeit.dto.request.BinaryContentCreateRequest;
import com.sprint.mission.discodeit.dto.request.UserCreateRequest;
import com.sprint.mission.discodeit.dto.request.UserStatusUpdateRequest;
import com.sprint.mission.discodeit.dto.request.UserUpdateRequest;
import com.sprint.mission.discodeit.entity.BinaryContent;
import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.entity.UserStatus;
import com.sprint.mission.discodeit.service.UserService;
import com.sprint.mission.discodeit.service.UserStatusService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

// 요청을 받는 클래스라는 표시입니다. Spring이 Bean으로 등록하고 요청 주소와 메서드를 연결합니다.
@Controller
// 메서드가 반환한 객체를 화면 이름으로 보지 않고 JSON으로 바꿔 응답 본문에 씁니다.
@ResponseBody
// 이 클래스의 모든 주소 앞에 /api/user가 붙습니다.
@RequestMapping("/api/user")
// final 필드를 받는 생성자를 Lombok이 만들고 Spring이 그 생성자로 Service를 넣어 줍니다.
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;
    private final UserStatusService userStatusService;
    @RequestMapping(path = "/create", method = RequestMethod.POST, consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<User> create(
            @RequestPart("userCreateRequest") UserCreateRequest userCreateRequest,
            @RequestPart(value ="profile", required = false) MultipartFile profile){

        Optional<BinaryContentCreateRequest> profileRequest = BinaryContentRequestConverter.toRequest(profile);
    User createdUser = userService.create(userCreateRequest,profileRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdUser);
    }




    // GET /api/user/findAll
    @RequestMapping(path = "/findAll", method = RequestMethod.GET)
    public ResponseEntity<List<UserDto>> findAll() {
        List<UserDto> users = userService.findAll();
        return ResponseEntity.ok(users);
    }
    // PUT /api/user/update?userId=...
    @RequestMapping(path = "/update", method = RequestMethod.PUT, consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<User> update(
            // 주소 뒤 ?userId=값 을 UUID로 바꿔 받습니다. UUID 형태가 아닐 경우 400 에러.
            @RequestParam("userId") UUID userId,
            @RequestPart("userUpdateRequest") UserUpdateRequest userUpdateRequest,
            @RequestPart(value = "profile", required = false) MultipartFile profile
    ) {
        Optional<BinaryContentCreateRequest> profileRequest = BinaryContentRequestConverter.toRequest(profile);
        User updatedUser = userService.update(userId, userUpdateRequest, profileRequest);
        return ResponseEntity.ok(updatedUser);
    }

    // DELETE /api/user/delete?userId=...
    @RequestMapping(path = "/delete", method = RequestMethod.DELETE)
    public ResponseEntity<Void> delete(@RequestParam("userId") UUID userId) {
        userService.delete(userId);
        // 돌려줄 내용이 없으므로 본문 없이 204 No Content로 응답합니다.
        return ResponseEntity.noContent().build();
    }

    // PUT /api/user/updateUserStatusByUserId?userId=...
    @RequestMapping(path = "/updateUserStatusByUserId", method = RequestMethod.PUT)
    public ResponseEntity<UserStatus> updateUserStatusByUserId(
            @RequestParam("userId") UUID userId,
            // 요청 본문의 JSON을 DTO로 바꿔 받습니다.
            @RequestBody UserStatusUpdateRequest request
    ) {
        UserStatus updatedUserStatus = userStatusService.updateByUserId(userId, request);
        return ResponseEntity.ok(updatedUserStatus);
    }

}