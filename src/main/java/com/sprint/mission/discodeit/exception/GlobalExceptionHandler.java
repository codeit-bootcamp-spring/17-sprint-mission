package com.sprint.mission.discodeit.exception;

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
    public  ResponseEntity<String> handleNotFound(NoSuchElementException e){
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
    }

    // 요청값이 규칙에 어긋날때 사용. 400으로 응답
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleBadRequest(IllegalArgumentException e){
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
    }
}
