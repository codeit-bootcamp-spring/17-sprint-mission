package com.sprint.mission.discodeit.controller.api;

import com.sprint.mission.discodeit.dto.*;
import com.sprint.mission.discodeit.entity.ReadStatus;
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

@Tag(name = "Message", description = "Message API")
public interface MessageApi {
    @Operation(summary = "Message 등록")
    @ApiResponse(responseCode = "201", description ="Message가 성공적으로 생성됨")
    @ApiResponse(responseCode = "400", description = "Message가 이미 존재함",
            content = @Content(examples = @ExampleObject(value = "Message already exists")))
    ResponseEntity<MessageDto> create(
            @Parameter(description = "Message 생성 정보") MessageCreateRequest messageCreateRequest,
            @Parameter(description = "attachments 생성 정보") List<MultipartFile> attachments
    );

    @Operation(summary = "Message 정보 수정")
    @ApiResponse(responseCode = "200", description = "Message 정보가 성공적으로 수정됨")
    @ApiResponse(responseCode = "400", description = "같은 Message 이미 존재함",
            content = @Content(examples = @ExampleObject(value = "Message already exists")))
    ResponseEntity<MessageDto> update(
            @Parameter(description = "수정할 Message Id") UUID messageId,
            @Parameter(description = "수정할 Message 생성 정보") MessageUpdateRequest messageUpdateRequest
    );

    @Operation(summary = "Message 삭제")
    @ApiResponse(responseCode = "204", description = "Message 정보가 성공적으로 삭제됨")
    @ApiResponse(responseCode = "404",description = "Message를 찾을 수 없음",
            content = @Content(examples = @ExampleObject(value = "Message with id {id} not found")))
    ResponseEntity<Void> delete(
            @Parameter(description = "삭제할 Message Id") UUID channelId
    );

    @Operation(summary = "Message 목록 조회")
    @ApiResponse(responseCode = "200", description = "Message 목록 조회 성공")
    ResponseEntity<List<MessageDto>> findAll(
            @Parameter(description = "조회할 channel Id") UUID channelId
    );
}
