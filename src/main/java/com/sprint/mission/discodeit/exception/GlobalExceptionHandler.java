package com.sprint.mission.discodeit.exception;

import com.sprint.mission.discodeit.dto.response.ErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.NoSuchElementException;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // 404: 요청한 id의 데이터가 없음
    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(NoSuchElementException e) {
        return toResponse(HttpStatus.NOT_FOUND, e.getMessage());
    }

    // 401: 로그인 실패 (사용자 없음·비밀번호 틀림을 구분하지 않음)
    @ExceptionHandler(AuthenticationFailedException.class)
    public ResponseEntity<ErrorResponse> handleUnauthorized(AuthenticationFailedException e) {
        return toResponse(HttpStatus.UNAUTHORIZED, e.getMessage());
    }

    // 400: 요청 내용이 규칙 위반 (중복, PRIVATE 채널 수정)
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleBadRequest(IllegalArgumentException e) {
        return toResponse(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    // 400: URL 파라미터 형식 오류 (예: userId에 UUID가 아닌 값)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException e) {
        return toResponse(HttpStatus.BAD_REQUEST,
                "'" + e.getName() + "' 값의 형식이 올바르지 않습니다: " + e.getValue());
    }

    // 400: 요청 본문 JSON 형식 오류
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleNotReadable(HttpMessageNotReadableException e) {
        return toResponse(HttpStatus.BAD_REQUEST, "요청 본문(JSON)을 읽을 수 없습니다. 형식을 확인하세요.");
    }

    // 나머지 전부
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleException(Exception e) {
        // Spring이 상태 코드를 이미 정해 둔 요청 오류 (파라미터 누락, 없는 URL, 잘못된 메서드 등)
        if (e instanceof org.springframework.web.ErrorResponse springError) {
            return toResponse(springError.getStatusCode(), e.getMessage());
        }
        // 진짜 서버 오류: 로그에 전체 내용을 남기고, 클라이언트에는 자세한 내용을 숨김
        log.error("처리하지 못한 예외가 발생했습니다.", e);
        return toResponse(HttpStatus.INTERNAL_SERVER_ERROR, "서버 내부 오류가 발생했습니다.");
    }

    private ResponseEntity<ErrorResponse> toResponse(HttpStatusCode status, String message) {
        return ResponseEntity.status(status).body(ErrorResponse.of(status, message));
    }
}