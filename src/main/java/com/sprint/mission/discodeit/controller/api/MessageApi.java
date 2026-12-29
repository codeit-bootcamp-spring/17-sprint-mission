package com.sprint.mission.discodeit.controller.api;

import com.sprint.mission.discodeit.dto.MessageCreateRequest;
import com.sprint.mission.discodeit.dto.MessageDto;
import com.sprint.mission.discodeit.dto.MessageUpdateRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@Tag(name = "Message", description = "Message API")
public interface MessageApi {

  @Operation(summary = "Message 생성")
  @ApiResponse(responseCode = "201", description = "Message가 성공적으로 생성됨")
  @ApiResponse(
      responseCode = "404",
      description = "Channel 이나 User 를 찾을 수 없음",
      content =
          @Content(
              mediaType = "*/*",
              examples = {
                @ExampleObject(value = "채널을 찾을 수 없습니다: id= {channelId}"),
                @ExampleObject(value = "사용자를 찾을 수 없습니다: id= {authorId}")
              }))
  ResponseEntity<MessageDto> create(
      @Parameter(description = "Message 생성 정보") MessageCreateRequest messageCreateRequest,
      @Parameter(description = "Message 첨부 이미지") List<MultipartFile> attachments);

  @Operation(summary = "Message 정보 수정")
  @ApiResponse(responseCode = "200", description = "Message 정보가 성공적으로 수정됨")
  @ApiResponse(
      responseCode = "404",
      description = "Message를 찾을 수 없음",
      content = @Content(examples = @ExampleObject(value = "메시지를 찾을 수 없습니다: id= {messageId}")))
  // ※ 메시지 첨부 파일 수정 기능을 추가하면서 제공된 API 명세와 달라짐.
  ResponseEntity<MessageDto> update(
      @Parameter(description = "수정할 Message ID") UUID messageId,
      @Parameter(description = "수정할 Message 정보") MessageUpdateRequest messageUpdateRequest,
      @Parameter(description = "수정할 Message 첨부 이미지") List<MultipartFile> attachments);

  @Operation(summary = "Message 삭제")
  @ApiResponse(responseCode = "204", description = "Message가 성공적으로 삭제됨")
  @ApiResponse(
      responseCode = "404",
      description = "Message를 찾을 수 없음",
      content = @Content(examples = @ExampleObject(value = "메시지를 찾을 수 없습니다: id= {messageId}")))
  ResponseEntity<Void> delete(@Parameter(description = "삭제할 Message ID") UUID messageId);

  @Operation(summary = "Channel의 전체 Message 목록 조회")
  @ApiResponse(responseCode = "200", description = "Message 목록 조회 성공")
  ResponseEntity<List<MessageDto>> findAllByChannelId(
      @Parameter(description = "Channel의 전체 메시지 조회") UUID channelId);
}
