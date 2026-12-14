package com.sprint.mission.discodeit.controller;

import com.sprint.mission.discodeit.dto.*;
import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.entity.UserStatus;
import com.sprint.mission.discodeit.service.UserService;
import com.sprint.mission.discodeit.service.UserStatusService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Controller
@ResponseBody
@RequestMapping("/api/user")
// final 필드를 받는 생성자를 위해 Lombok 활용 Spring이 그 생성자로 Service 넣어주기
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;
    private final UserStatusService userStatusService;
    private final BinaryContentRequestConverter binaryContentRequestConverter;

    //GET
    @RequestMapping(path = "/findAll", method = RequestMethod.GET) //컬렉션 프레임워크 사용
    public ResponseEntity<List<UserDto>> findAll() {
        List<UserDto> users = userService.findAll();
        return ResponseEntity.ok(users);
    }
    // PUT /update?userID= ...
    @RequestMapping(path = "/update", method = RequestMethod.PUT, consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<UserDto> update(
            //  주소 뒤 ?userId= 값을 UUID로 바꿔 받습니다. UUID 형태가 아니라면 400에러
            @RequestParam("userId") UUID userId,
            @RequestPart("userUpdateRequest")UserUpdateRequest userUpdateRequest,
            @RequestPart(value = "profile", required =false) MultipartFile profile
            ) {
        Optional<BinaryContentCreateRequest> profileRequest = BinaryContentRequestConverter.toRequest(profile);
        UserDto updatedUser = userService.update(userId, userUpdateRequest, profileRequest);
        return ResponseEntity.ok(updatedUser);
    }
    // DELETE /delete?userId=...
    @RequestMapping(path = "/delete", method = RequestMethod.DELETE)
    public ResponseEntity<Void> delete(@RequestParam("userId") UUID userId) {
        userService.delete(userId);
        //돌려줄 내용이 없으므로 본문없이 204 no Content로 응답
        return ResponseEntity.noContent().build();
    }
    // PUT /updateUserStatusByUserId?userId=...
    @RequestMapping(path = "/updateUserStatusByUserId", method = RequestMethod.PUT)
    public ResponseEntity<UserStatus> updateUserStatusByUserId(
            @RequestParam("userId") UUID userId,
            @RequestBody UserStatusUpdateRequest request
    ) {
        UserStatus updatedUserStatus =userStatusService.updateByUserId(userId, request);
        return ResponseEntity.ok(updatedUserStatus);
    }


    //경로와 본문이 multipart.form-data인 요청만 받음 다른형식이면 415에러
    @RequestMapping(path = "/create", method = RequestMethod.POST, consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<UserDto> create(
            // multipart 본문에서 이름이 userCreateRequest인 조각(JSON)을 꺼내 DTO로 바꿉니다.??
            @RequestPart("userCreateRequest") UserCreateRequest userCreateRequest,
            // 이름이 profile인 파일 조각입니다. required(필수적인) = false 라서 보내지 않으면 null이 들어옵니다.
            @RequestPart(value = "profile", required = false) MultipartFile profile
    ) {
        // 파일이 있으면 Service가 받는 DTO로 바꾸고 없으면 Optional(있을수도 없을수도).empty(비어있는)()를 넘깁니다
        Optional<BinaryContentCreateRequest> profileRequest = BinaryContentRequestConverter.toRequest(profile);
        UserDto createdUser = userService.create(userCreateRequest, profileRequest);

        return ResponseEntity.status(HttpStatus.CREATED).body(createdUser);
    }
}
