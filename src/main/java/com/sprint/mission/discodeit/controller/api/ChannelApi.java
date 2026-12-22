package com.sprint.mission.discodeit.controller.api;

import com.sprint.mission.discodeit.dto.ChannelDto;
import com.sprint.mission.discodeit.dto.PrivateChannelCreateRequest;
import com.sprint.mission.discodeit.dto.PublicChannelCreateRequest;
import com.sprint.mission.discodeit.dto.PublicChannelUpdateRequest;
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

    @Operation(summary = "Public Channel 등록")
    @ApiResponse(responseCode = "201", description = "Public Channel이 성공적으로 생성됨")

    ResponseEntity<ChannelDto> createPublic(@Parameter(description = "Public Channel 생성 정보")PublicChannelCreateRequest request);


    @Operation(summary = "Private Channel 등록")
    @ApiResponse(responseCode = "202", description = "Private Channel이 성공적으로 생성됨")
    @ApiResponse(responseCode = "400", description = "participantIds가 비어있음",
    content = @Content(examples = @ExampleObject(name = "참여자 없음", value = "participantIds는 비워둘 수 없습니다")))
    @ApiResponse(responseCode = "404", description = "participantIds가 비어있거나 존재하지 않는 User가 포함됨",
            content = @Content(examples = @ExampleObject(name = "존재하지 않는 User", value = "User with id {userId} not found")))

    ResponseEntity<ChannelDto> createPrivate(@Parameter(description = "Private Channel 생성 정보")PrivateChannelCreateRequest request);


    @Operation(summary = "Public Channel 수정")
    @ApiResponse(responseCode = "200", description = "Public Channel이 성공적으로 수정됨")
    @ApiResponse(responseCode = "400", description = "Channel의 타입이 Private Channel임",
            content = @Content(examples = @ExampleObject(name = "채널 타입이 잘못됨", value = "비공개 채널임")))
    public ResponseEntity<ChannelDto> update(@Parameter(description = "수정할 Channel ID") UUID channelId,
                                             @Parameter(description = "수정할 Channel 정보")PublicChannelUpdateRequest request);


    @Operation(summary = "Channel 삭제")
    @ApiResponse(responseCode = "204", description = "Channel이 성공적으로 삭제됨")
    @ApiResponse(responseCode = "404", description = "Channel을 찾을 수 없음",
            content = @Content(examples = @ExampleObject(value = "Channel with id {id} not found")))
    public ResponseEntity<Void> delete(@Parameter(description = "삭제할 Channel ID") UUID channelId);


    @Operation(summary = "해당 User의 참가 Channel목록 조회")
    @ApiResponse(responseCode = "200", description = "Channel 목록 조회 성공")
    @ApiResponse(responseCode = "404", description = "해당 User를 찾을 수 없음",
    content = @Content(examples = @ExampleObject(value = "User with id {userId} not found")))
    public ResponseEntity<List<ChannelDto>> findAllByUserId(@Parameter(description = "해당 User의 ID")UUID userId);
}
