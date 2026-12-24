package com.sprint.mission.discodeit.controller.api;

import com.sprint.mission.discodeit.dto.data.UserDto;
import com.sprint.mission.discodeit.dto.request.UserCreateRequest;
import com.sprint.mission.discodeit.dto.request.UserStatusUpdateRequest;
import com.sprint.mission.discodeit.dto.request.UserUpdateRequest;
import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.entity.UserStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

// @Tag: Swagger UI에서 이 인터페이스의 API를 User라는 묶음으로 모읍니다.
@Tag(name = "User", description = "User API")
public interface UserApi {

    // @Operation: API 하나의 제목입니다.
    @Operation(summary = "User 등록")
    // @ApiResponse: 이 API가 응답하는 상태 코드와 그 의미입니다. 코드마다 한 줄씩 적습니다.
    @ApiResponse(responseCode = "201", description = "User가 성공적으로 생성됨")
    // content에 예시를 적으면 문서에 오류 메시지 예시가 함께 출력됩니다.
    @ApiResponse(responseCode = "400", description = "같은 email 또는 username를 사용하는 User가 이미 존재함",
            content = @Content(examples = @ExampleObject(value = "User with email {email} already exists")))
    ResponseEntity<User> create(
            // @Parameter: 매개변수의 설명입니다.
            @Parameter(description = "User 생성 정보") UserCreateRequest userCreateRequest,
            @Parameter(description = "User 프로필 이미지") MultipartFile profile
    );

    @Operation(summary = "User 정보 수정")
    @ApiResponse(responseCode = "200", description = "User 정보가 성공적으로 수정됨")
    @ApiResponse(responseCode = "400", description = "같은 email 또는 username를 사용하는 User가 이미 존재함",
            content = @Content(examples = @ExampleObject(value = "user with email {newEmail} already exists")))
    @ApiResponse(responseCode = "404", description = "User를 찾을 수 없음",
            content = @Content(examples = @ExampleObject(value = "User with id {userId} not found")))
    ResponseEntity<User> update(
            @Parameter(description = "수정할 User ID") UUID userId,
            @Parameter(description = "수정할 User 정보") UserUpdateRequest userUpdateRequest,
            @Parameter(description = "수정할 User 프로필 이미지") MultipartFile profile
    );

    @Operation(summary = "User 삭제")
    @ApiResponse(responseCode = "204", description = "User가 성공적으로 삭제됨")
    @ApiResponse(responseCode = "404", description = "User를 찾을 수 없음",
            content = @Content(examples = @ExampleObject(value = "User with id {id} not found")))
    ResponseEntity<Void> delete(
            @Parameter(description = "삭제할 User ID") UUID userId
    );

    @Operation(summary = "전체 User 목록 조회")
    @ApiResponse(responseCode = "200", description = "User 목록 조회 성공")
    ResponseEntity<List<UserDto>> findAll();

    @Operation(summary = "User 온라인 상태 업데이트")
    @ApiResponse(responseCode = "200", description = "User 온라인 상태가 성공적으로 업데이트됨")
    @ApiResponse(responseCode = "404", description = "해당 User의 UserStatus를 찾을 수 없음",
            content = @Content(examples = @ExampleObject(value = "UserStatus with userId {userId} not found")))
    ResponseEntity<UserStatus> updateUserStatusByUserId(
            @Parameter(description = "상태를 변경할 User ID") UUID userId,
            @Parameter(description = "변경할 User 온라인 상태 정보") UserStatusUpdateRequest request
    );
}