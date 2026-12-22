package com.sprint.mission.discodeit.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.NoSuchElementException;

// 모든 Controller에서 난 예외를 이 클래스 한 곳에서 처리합니다.
// Try catch 안써도됨
@ControllerAdvice
//반환한 문자열을 응답 본문에 그대로 사용합니다.
@ResponseBody
public class GlobalExceptionHandler {
    // 찾는 대상이 없을 때 Service가 던지는 예외 입니다. 400 Not Found로 응답
    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<String> handleNotFound(NoSuchElementException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
    }
    // 중복처럼 요청 값이 규칙에 어긋날 때 Service가 던지는 예외 입니다. 404 Bad Request로 응답
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleBadRequest(IllegalArgumentException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
    }

}
