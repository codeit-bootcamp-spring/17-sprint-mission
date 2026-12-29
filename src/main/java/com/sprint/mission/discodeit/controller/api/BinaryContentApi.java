package com.sprint.mission.discodeit.controller.api;

import com.sprint.mission.discodeit.dto.UserCreateRequest;
import com.sprint.mission.discodeit.entity.BinaryContent;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.UUID;

@Tag(name = "BinaryContent", description = "첨부 파일 API")
public interface BinaryContentApi {

  @Operation(summary = "BinaryContent 조회")
  @ApiResponse(responseCode = "200", description = "BinaryContent 조회 성공")
  @ApiResponse(
      responseCode = "404",
      description = "BinaryContent를 찾을 수 없음",
      content =
          @Content(examples = @ExampleObject(value = "콘텐츠를 찾을 수 없습니다. id= {binaryContentId}")))
  ResponseEntity<BinaryContent> find(
      @Parameter(description = "조회할 BinaryContent ID") UUID binaryContentId);

  @Operation(summary = "전체 BinaryContent 목록 조회")
  @ApiResponse(responseCode = "200", description = "BinaryContent 목록 조회 성공")
  ResponseEntity<List<BinaryContent>> findAllByIdIn(
      @Parameter(description = "조회할 BinaryContent ID 목록") List<UUID> binaryContentIds);
}
