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

@Tag(name = "ReadStatus", description = "ReadStatus API")
public interface ReadStatusApi {

    @Operation(summary = "ReadStatus 등록")
    @ApiResponse(responseCode = "201", description = "ReadStatus가 성공적으로 등록됨")
    @ApiResponse(responseCode = "400", description = "이미 존재하는 ReadStatus임",
    content = @Content(examples = @ExampleObject(value = "ReadStatus with id {id} already exists")))
    @ApiResponse(responseCode = "404", description = "User를 찾지 못하거나 Channel을 찾을 수 없음",
    content = @Content(examples = @ExampleObject(value = "User with id {userId} not found or Channel with id {channelId} not found")))
    ResponseEntity<ReadStatusDto> create(@Parameter(description = "ReadStatus 생성 정보")ReadStatusCreateRequest request);


    @Operation(summary = "ReadStatus 수정")
    @ApiResponse(responseCode = "200", description = "ReadStatus가 성공적으로 수정됨")
    @ApiResponse(responseCode = "404", description = "ReadStatus를 찾을 수 없음",
    content = @Content(examples = @ExampleObject(value = "ReadStatus with id {readStatusId} not found")))
    ResponseEntity<ReadStatusDto> update(@Parameter(description = "ReadStatus의 ID") UUID readId,
                                         @Parameter(description = "ReadStatus의 수정 정보")ReadStatusUpdateRequest request);

    @Operation(summary = "해당 User의 ReadStatus 목록 조회")
    @ApiResponse(responseCode = "200", description = "ReadStatus를 성공적으로 조회")
    @ApiResponse(responseCode = "404", description = "해당 User를 찾을 수 없음",
    content = @Content(examples = @ExampleObject(value = "User with id {userId} not found")))
    ResponseEntity<List<ReadStatusDto>> findAllByUserId(@Parameter(description = "해당 User의 ID")UUID userId);

}
