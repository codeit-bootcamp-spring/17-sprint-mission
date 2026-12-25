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

public interface ChannelApi {
    @Operation(summary = "Public Channel 등록")
    @ApiResponse(responseCode = "201", description ="Public Channel가 성공적으로 생성됨")
    @ApiResponse(responseCode = "400", description = "Public Channel가 이미 존재함",
            content = @Content(examples = @ExampleObject(value = "Public Channel already exists")))
    ResponseEntity<ChannelDto> createPublic(
            @Parameter(description = "Public Channel 생성 정보") PublicChannelCreateRequest request
    );

    @Operation(summary = "Private Channel 등록")
    @ApiResponse(responseCode = "201", description ="Private Channel가 성공적으로 생성됨")
    @ApiResponse(responseCode = "400", description = "Private Channel가 이미 존재함",
            content = @Content(examples = @ExampleObject(value = "Private Channel already exists")))
    ResponseEntity<ChannelDto> createPrivate(
            @Parameter(description = "Public Channel 생성 정보") PrivateChannelCreateRequest request
    );

    @Operation(summary = "Channel 정보 수정")
    @ApiResponse(responseCode = "200", description = "Channel 정보가 성공적으로 수정됨")
    @ApiResponse(responseCode = "400", description = "같은 Channel이 이미 존재함",
            content = @Content(examples = @ExampleObject(value = "Channel already exists")))
    ResponseEntity<ChannelDto> update(
            @Parameter(description = "수정할 ChannelId") UUID channelId,
            @Parameter(description = "수정할 Channel 정보") PublicChannelUpdateRequest request
    );

    @Operation(summary = "Channel 삭제")
    @ApiResponse(responseCode = "204", description = "Channel 정보가 성공적으로 삭제됨")
    @ApiResponse(responseCode = "404",description = "Channel을 찾을 수 없음",
            content = @Content(examples = @ExampleObject(value = "Channel with id {id} not found")))
    ResponseEntity<Void> delete(
            @Parameter(description = "삭제할 Channel Id") UUID ChannelId
    );

    @Operation(summary = "Channel 목록 조회")
    @ApiResponse(responseCode = "200", description = "Channel 목록 조회 성공")
    ResponseEntity<List<ChannelDto>> findAll(
            @Parameter(description = "조회할 User ID") UUID userId
    );
}
