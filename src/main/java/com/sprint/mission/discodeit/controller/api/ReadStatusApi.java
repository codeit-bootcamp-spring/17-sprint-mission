package com.sprint.mission.discodeit.controller.api;

import com.sprint.mission.discodeit.dto.ReadStatusCreateRequest;
import com.sprint.mission.discodeit.dto.ReadStatusDto;
import com.sprint.mission.discodeit.dto.ReadStatusUpdateRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.UUID;

@Tag(name = "ReadStatus", description = "Message 읽음 상태 API")
public interface ReadStatusApi {

    // ---  POST    /api/readStatuses : Message 읽음 상태 생성 ---
    // region create
    @Operation(summary = "Message 읽음 상태 생성")
    @ApiResponse(responseCode = "201", description = "Message 읽음 상태가 성공적으로 생성됨")
    @ApiResponse(responseCode = "400", description = "이미 읽음 상태가 존재함",
            content = @Content(examples = @ExampleObject(value = "ReadStatus with userId {userId} and channelId {channelId} already exists")))
    @ApiResponse(responseCode = "404", description = "Channel 또는 User를 찾을 수 없음",
            content = @Content(examples = @ExampleObject(value = "Channel | User with id {channelId | userId} not found")))
    ResponseEntity<ReadStatusDto> create(

            ReadStatusCreateRequest request
    );
    // endregion

    // ---  GET     /api/readStatuses?userId= : User의 Message 읽음 상태 목록 조회 ---
    // region findAllByUserId
    @Operation(summary = "User의 Message 읽음 상태 목록 조회")
    @ApiResponse(responseCode = "200", description = "Message 읽음 상태 목록 조회 성공")
    ResponseEntity<List<ReadStatusDto>> findAllByUserId(

            @Parameter(description = "조회할 User ID")
            UUID userId
    );
    // endregion

    // ---  PATCH   /api/readStatuses/{readStatusId} : Message 읽음 상태 수정 ---
    // region update
    @Operation(summary = "Message 읽음 상태 수정")
    @ApiResponse(responseCode = "200", description = "Message 읽음 상태가 성공적으로 수정됨")
    @ApiResponse(responseCode = "404", description = "Message 읽음 상태를 찾을 수 없음",
            content = @Content(examples = @ExampleObject(value = "ReadStatus with id {readStatusId} not found")))
    ResponseEntity<ReadStatusDto> update(

            @Parameter(description = "수정할 읽음 상태 ID")
            UUID readStatusId,

            ReadStatusUpdateRequest request
    );
    // endregion

}
