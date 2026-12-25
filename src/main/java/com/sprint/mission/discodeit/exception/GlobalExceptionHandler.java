package com.sprint.mission.discodeit.exception;

import com.sprint.mission.discodeit.dto.ErrorResponseDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.NoSuchElementException;

//모든 controller에서 난 예외처리
@ControllerAdvice
//반환한 문자열 사용
@ResponseBody
public class GlobalExceptionHandler {
    // 대상이 없을 시 service가 던지는 예외. 404로 응답
    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<ErrorResponseDto> handleNotFound(NoSuchElementException e){
        return buildErrorResponse(HttpStatus.NOT_FOUND, e.getMessage());
    }

    // 요청값이 규칙에 어긋날때 사용. 400으로 응답
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponseDto> handleBadRequest(IllegalArgumentException e){
        return buildErrorResponse(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    // 파일 저장소 I/O 실패 등 서버 내부 오류. 500으로 응답
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErrorResponseDto> handleBadRequest(IllegalStateException e){
        return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
    }

    //공통 응답 생성 메소드
    private ResponseEntity<ErrorResponseDto> buildErrorResponse(HttpStatus status, String message){
        ErrorResponseDto responseDto = new ErrorResponseDto(
                status.value(),
                status.name(),
                message
        );
        return ResponseEntity.status(status).body(responseDto);
    }

}
