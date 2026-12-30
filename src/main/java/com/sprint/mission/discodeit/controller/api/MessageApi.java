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

import java.util.List;
import java.util.UUID;

@Tag(name = "Message", description = "Message API")
public interface MessageApi {

    // ---  POST    /api/messages : Message 생성 ---
    // region create
    @Operation(summary = "Message 생성")
    @ApiResponse(responseCode = "201", description = "Message가 성공적으로 생성됨")
    @ApiResponse(responseCode = "404", description = "Channel 또는 User를 찾을 수 없음",
            content = @Content(examples = @ExampleObject(value = "Channel | Author with id {channelId | authorId} not found")))
    ResponseEntity<MessageDto> create(

            MessageCreateRequest request,

            @Parameter(description = "Message 첨부 파일들")
            List<MultipartFile> attachments
    );
    // endregion

    // ---  PATCH   /api/messages/{messageId} : Message 내용 수정 ---
    // region update
    @Operation(summary = "Message 내용 수정")
    @ApiResponse(responseCode = "200", description = "Message가 성공적으로 수정됨")
    @ApiResponse(responseCode = "404", description = "Message를 찾을 수 없음",
            content = @Content(examples = @ExampleObject(value = "Message with id {messageId} not found")))
    ResponseEntity<MessageDto> update(

            @Parameter(description = "수정할 Message ID")
            UUID messageId,

            MessageUpdateRequest request
    );
    // endregion

    // ---  GET     /api/messages?channelId= : Channel의 Message 목록 조회 ---
    // region findAllByChannelId
    @Operation(summary = "Channel의 Message 목록 조회")
    @ApiResponse(responseCode = "200", description = "Message 목록 조회 성공")
    ResponseEntity<List<MessageDto>> findAllByChannelId(

            @Parameter(description = "조회할 Channel ID")
            UUID channelId
    );
    // endregion

    // ---  DELETE  /api/messages/{messageId} : Message 삭제 ---
    // region delete
    @Operation(summary = "Message 삭제")
    @ApiResponse(responseCode = "204", description = "Message가 성공적으로 삭제됨")
    @ApiResponse(responseCode = "404", description = "Message를 찾을 수 없음",
            content = @Content(examples = @ExampleObject(value = "Message with id {messageId} not found")))
    ResponseEntity<Void> delete(

            @Parameter(description = "삭제할 Message ID")
             UUID messageId
    );
    // endregion

}
