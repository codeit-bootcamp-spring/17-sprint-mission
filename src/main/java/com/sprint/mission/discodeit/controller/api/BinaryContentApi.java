package com.sprint.mission.discodeit.controller.api;

import com.sprint.mission.discodeit.dto.BinaryContentDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.UUID;

@Tag(name = "BinaryContent", description = "BinaryContent Api")
public interface BinaryContentApi {

    @Operation(summary = "특정 BinaryContent 조회")
    @ApiResponse(responseCode = "200", description = "BinaryContent를 성공적으로 조회")
    @ApiResponse(responseCode = "404", description = "해당 BinaryContent를 찾을 수 없음")
    ResponseEntity<BinaryContentDto> find(@Parameter(description = "해당 BinaryContent의 ID")UUID binaryId);

    @Operation(summary = "id목록을 받아서 해당하는 BinaryContent를 조회")
    @ApiResponse(responseCode = "200", description = "BinaryContent를 성공적으로 조회")
    ResponseEntity<List<BinaryContentDto>> findAllByIdIn(@Parameter(description = "ID 목록")List<UUID> binaryContentIds);
}
