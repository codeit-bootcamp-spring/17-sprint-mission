package com.sprint.mission.discodeit.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum CommonErrorCode implements ErrorCode {

    // --- 공통 ---
    VALIDATION_ERROR(
            HttpStatus.BAD_REQUEST,
            "요청한 값이 유효하지 않습니다."),
    MALFORMED_REQUEST(
            HttpStatus.BAD_REQUEST,
            "요청 본문을 읽을 수 없습니다."),
    TYPE_MISMATCH(
            HttpStatus.BAD_REQUEST,
            "요청 값의 타입이 올바르지 않습니다."),
    MISSING_REQUEST_PART(
            HttpStatus.BAD_REQUEST,
            "필수 요청 데이터가 누락되었습니다."),

    // --- File 4xx ---
    INVALID_FILE(
            HttpStatus.BAD_REQUEST,
            "유효하지 않은 파일입니다."),
    // --- File 5xx ---
    FILE_READ_ERROR(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "파일을 읽는 중 오류가 발생했습니다."),
    FILE_WRITE_ERROR(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "파일을 저장하는 중 오류가 발생했습니다."),
    FILE_DELETE_ERROR(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "파일을 삭제하는 중 오류가 발생했습니다."),
    DIRECTORY_CREATE_ERROR(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "디렉터리를 생성하는 중 오류가 발생했습니다."),
    DIRECTORY_READ_ERROR(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "디렉터리를 조회하는 중 오류가 발생했습니다."),

    // --- 처리되지 않은 예외 ---
    UNHANDLED_EXCEPTION(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "예기치 않은 서버 오류가 발생했습니다.");

    private final HttpStatus status;
    private final String message;

    @Override
    public String getType() {
        return "COMMON";
    }
}
