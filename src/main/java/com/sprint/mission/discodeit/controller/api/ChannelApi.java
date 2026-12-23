package com.sprint.mission.discodeit.controller.api;

import com.sprint.mission.discodeit.dto.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.UUID;

@Tag(name = "Channel", description = "Channel API")
public interface ChannelApi {

  @Operation(summary = "Public Channel 생성")
  @ApiResponse(responseCode = "201", description = "Public Channel이 성공적으로 생성됨")
  ResponseEntity<ChannelDto> createPublic(
      @Parameter(description = "공개 Channel 생성 정보")
          PublicChannelCreateRequest publicChannelCreateRequest);

  @Operation(summary = "Private Channel 생성")
  @ApiResponse(responseCode = "201", description = "Private Channel이 성공적으로 생성됨")
  @ApiResponse(
      responseCode = "400",
      description = "participantIds 가 비어있음",
      content = @Content(examples = @ExampleObject(value = "participantIds는 비워 둘 수 없습니다.")))
  ResponseEntity<ChannelDto> createPrivate(
      @Parameter(description = "비공개 Channel 생성 정보")
          PrivateChannelCreateRequest privateChannelCreateRequest);

  @Operation(summary = "Channel 정보 수정")
  @ApiResponse(responseCode = "200", description = "Channel 정보가 성공적으로 수정됨")
  @ApiResponse(
      responseCode = "400",
      description = "비공개 채널은 수정할 수 없음",
      content = @Content(examples = @ExampleObject(value = "비공개 채널은 변경할 수 없습니다.")))
  @ApiResponse(
      responseCode = "404",
      description = "채널을 찾을 수 없음",
      content = @Content(examples = @ExampleObject(value = "채널을 찾을 수 없습니다. id= {channelId}")))
  ResponseEntity<ChannelDto> updatePublic(
      @Parameter(description = "수정할 Channel ID") UUID userId,
      @Parameter(description = "수정할 Channel 정보") PublicChannelUpdateRequest request);

  @Operation(summary = "Channel 삭제")
  @ApiResponse(responseCode = "204", description = "Channel이 성공적으로 삭제됨")
  @ApiResponse(
      responseCode = "404",
      description = "채널을 찾을 수 없음",
      content = @Content(examples = @ExampleObject(value = "채널을 찾을 수 없습니다. id= {channelId}")))
  ResponseEntity<Void> delete(@Parameter(description = "삭제할 Channel ID") UUID channelId);

  @Operation(summary = "사용자의 전체 Channel 목록 조회")
  @ApiResponse(responseCode = "200", description = "Channel 목록 조회 성공")
  ResponseEntity<List<ChannelDto>> findAll(@Parameter(description = "검색할 User ID") UUID userId);
}
