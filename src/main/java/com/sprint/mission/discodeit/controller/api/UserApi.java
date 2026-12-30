package com.sprint.mission.discodeit.controller.api;

import com.sprint.mission.discodeit.dto.*;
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

@Tag(name = "User", description = "User API")
public interface UserApi {

    // ---  POST    /api/users : User 등록 ---
    // region create
    @Operation(summary = "User 등록")
    @ApiResponse(responseCode = "201", description = "User가 성공적으로 생성됨")
    @ApiResponse(responseCode = "400", description = "같은 email 또는 username를 사용하는 User가 이미 존재함",
            content = @Content(examples = @ExampleObject(value = "User with email {email} already exists")))
    ResponseEntity<UserDto> create(

            UserCreateRequest request,

            @Parameter(description = "User 프로필 이미지")
            MultipartFile profile
    );
    // endregion

    // ---  PATCH   /api/users : User 정보 수정 ---
    // region update
    @Operation(summary = "User 정보 수정")
    @ApiResponse(responseCode = "200", description = "User 정보가 성공적으로 수정됨")
    @ApiResponse(responseCode = "400", description = "같은 email 또는 username를 사용하는 User가 이미 존재함",
            content = @Content(examples = @ExampleObject(value = "user with email {newEmail} already exists")))
    @ApiResponse(responseCode = "404", description = "User를 찾을 수 없음",
            content = @Content(examples = @ExampleObject(value = "User with id {userId} not found")))
    ResponseEntity<UserDto> update(

            @Parameter(description = "수정할 User ID")
            UUID userId,

            UserUpdateRequest userUpdateRequest,

            @Parameter(description = "수정할 User 프로필 이미지")
            MultipartFile profile
    );
    // endregion

    // ---  GET     /api/users : 전체 User 목록 조회 ---
    // region findAll
    @Operation(summary = "전체 User 목록 조회")
    @ApiResponse(responseCode = "200", description = "User 목록 조회 성공")
    ResponseEntity<List<UserDto>> findAll();
    //endregion

    // ---  DELETE  /api/users/{userId} : User 삭제 ---
    // region delete
    @Operation(summary = "User 삭제")
    @ApiResponse(responseCode = "204", description = "User가 성공적으로 삭제됨")
    @ApiResponse(responseCode = "404", description = "User를 찾을 수 없음",
            content = @Content(examples = @ExampleObject(value = "User with id {id} not found")))
    ResponseEntity<Void> delete(

            @Parameter(description = "삭제할 User ID")
            UUID userId
    );
    // endregion

    // ---  PATCH  /api/users/{userId}/userStatus : User 온라인 상태 업데이트 ---
    // region updateUserStatusByUserId
    @Operation(summary = "User 온라인 상태 업데이트")
    @ApiResponse(responseCode = "200", description = "User 온라인 상태가 성공적으로 업데이트됨")
    @ApiResponse(responseCode = "404", description = "해당 User의 UserStatus를 찾을 수 없음",
            content = @Content(examples = @ExampleObject(value = "UserStatus with userId {userId} not found")))
    ResponseEntity<UserStatusDto> updateUserStatusByUserId(

            @Parameter(description = "상태를 변경할 User ID")
            UUID userId,

            UserStatusUpdateRequest request
    );
    // endregion

}
