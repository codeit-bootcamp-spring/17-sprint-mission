package com.sprint.mission.discodeit.controller.api;

import com.sprint.mission.discodeit.dto.ReadStatusCreateRequest;
import com.sprint.mission.discodeit.dto.ReadStatusDto;
import com.sprint.mission.discodeit.dto.ReadStatusUpdateRequest;
import com.sprint.mission.discodeit.entity.ReadStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.UUID;

@Tag(name = "ReadStatus", description = "ReadStatus API")
public interface ReadStatusApi {
    @Operation(summary = "ReadStatus 등록")
    @ApiResponse(responseCode = "201", description ="ReadStatus가 성공적으로 생성됨")
    @ApiResponse(responseCode = "400", description = "ReadStatus가 이미 존재함",
            content = @Content(examples = @ExampleObject(value = "ReadStatus already exists")))
    ResponseEntity<ReadStatusDto> create(
            @Parameter(description = "ReadStatus 생성 정보") ReadStatusCreateRequest readStatusCreateRequest
    );

    @Operation(summary = "ReadStatus 정보 수정")
    @ApiResponse(responseCode = "200", description = "ReadStatus 정보가 성공적으로 수정됨")
    @ApiResponse(responseCode = "400", description = "같은 ReadStatus 이미 존재함",
            content = @Content(examples = @ExampleObject(value = "ReadStatus already exists")))
    ResponseEntity<ReadStatusDto> update(
            @Parameter(description = "수정할 ReadStatus ID") UUID readStatusId,
            @Parameter(description = "수정할 ReadStatus 정보") ReadStatusUpdateRequest request
    );

    @Operation(summary = "ReadStatus 목록 조회")
    @ApiResponse(responseCode = "200", description = "ReadStatus 목록 조회 성공")
    ResponseEntity<List<ReadStatusDto>> findAllByUserId(
            @Parameter(description = "조회할 User ID") UUID userId
    );
}
