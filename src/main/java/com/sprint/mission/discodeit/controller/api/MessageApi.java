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
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.nio.channels.MulticastChannel;
import java.util.List;
import java.util.UUID;

@Tag(name = "Message", description = "Message Api")
public interface MessageApi {

    @Operation(summary = "Message 등록")
    @ApiResponse(responseCode = "201", description = "Message를 성공적으로 등록함")
    @ApiResponse(responseCode = "404", description = "User 또는 Channel을 찾을 수 없음",
    content = @Content(mediaType = "*/*", examples = {
            @ExampleObject(name = "User not found", value = "User with id {userId} not found"),
            @ExampleObject(name = "Channel not found", value = "Channel with id {channelId} not found")
    }))
    public ResponseEntity<MessageDto> create(@Parameter(description = "Message 생성 정보") MessageCreateRequest request,
                                             @Parameter(description = "첨부파일 (여러개 가능)") List<MultipartFile> attachments);


    @Operation(summary = "Message 수정")
    @ApiResponse(responseCode = "200", description = "Message를 성공적으로 수정")
    @ApiResponse(responseCode = "404", description = "Message를 찾을 수 없음",
    content = @Content(examples = @ExampleObject(value = "Message with id {id} not found")))
    ResponseEntity<MessageDto> update(@Parameter(description = "수정할 Message의 ID")UUID messageId,
                                      @Parameter(description = "Message 수정 정보")MessageUpdateRequest request);


    @Operation(summary = "Message 삭제")
    @ApiResponse(responseCode = "204", description = "Message를 성공적으로 삭제")
    @ApiResponse(responseCode = "404", description = "Message를 찾을 수 없음",
    content = @Content(examples = @ExampleObject(value = "Message with id {id} not found")))
    ResponseEntity<Void> delete(@Parameter(description = "삭제할 Message의 ID")UUID messageId);

    @Operation(summary = "해당 Channel의 Message 목록 조회")
    @ApiResponse(responseCode = "200", description = "해당 Channel의 Message 목록을 성공적으로 조회")
    @ApiResponse(responseCode = "404", description = "해당 Channel을 찾을 수 없음",
    content = @Content(examples = @ExampleObject(value = "Channel with id {channelId} not found")))
    ResponseEntity<List<MessageDto>> findByChannel(@Parameter(description = "해당 Channel의 ID")UUID channelId);

}
