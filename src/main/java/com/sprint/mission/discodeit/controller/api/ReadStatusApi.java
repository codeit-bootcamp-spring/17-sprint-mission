package com.sprint.mission.discodeit.controller.api;

import com.sprint.mission.discodeit.dto.ReadStatusCreateRequest;
import com.sprint.mission.discodeit.dto.ReadStatusUpdateRequest;
import com.sprint.mission.discodeit.entity.ReadStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.UUID;

@Tag(name = "ReadStatus", description = "Message 읽음 상태 API")
public interface ReadStatusApi {

  @Operation(summary = "Message 읽음 상태 생성")
  @ApiResponse(responseCode = "201", description = "Message 읽음 상태가 성공적으로 생성됨")
  @ApiResponse(
      responseCode = "404",
      description = "User 또는 Channel을 찾을 수 없음",
      content =
          @Content(
              mediaType = "*/*",
              examples = {
                @ExampleObject(value = "사용자를 찾을 수 없습니다. id= {userId}"),
                @ExampleObject(value = "채널을 찾을 수 없습니다. id= {channelId}")
              }))
  @ApiResponse(
      responseCode = "400",
      description = "읽음 상태가 이미 존재함",
      content = @Content(examples = @ExampleObject(value = "읽음 상태가 이미 존재합니다.")))
  ResponseEntity<ReadStatus> create(
      @Parameter(description = "ReadStatus 생성 정보") ReadStatusCreateRequest request);

  @Operation(summary = "ReadStatus 수정")
  @ApiResponse(responseCode = "200", description = "ReadStatus 정보가 성공적으로 수정됨")
  @ApiResponse(
      responseCode = "404",
      description = "ReadStatus를 찾을 수 없음",
      content = @Content(examples = @ExampleObject(value = "읽음 상태가 없습니다. id= {readStatusId}")))
  ResponseEntity<ReadStatus> update(
      @Parameter(description = "수정할 ReadStatus ID") UUID readStatusId,
      @Parameter(description = "수정할 ReadStatus 정보") ReadStatusUpdateRequest request);

  @Operation(summary = "User의 Message 읽음 상태 목록 조회")
  @ApiResponse(responseCode = "200", description = "읽음 상태 목록 조회 성공")
  ResponseEntity<List<ReadStatus>> findAllByUserId(
      @Parameter(description = "조회할 User ID") UUID userId);
}
