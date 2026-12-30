package com.sprint.mission.discodeit.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum BusinessErrorCode implements ErrorCode {

    // --- User ---
    USER_NOT_FOUND(
            HttpStatus.NOT_FOUND,
            "사용자를 찾을 수 없습니다."),
    DUPLICATE_USERNAME(
            HttpStatus.BAD_REQUEST,
            "이미 존재하는 사용자 이름입니다."),
    DUPLICATE_EMAIL(
            HttpStatus.BAD_REQUEST,
            "이미 존재하는 이메일입니다."),

    // --- Auth ---
    INVALID_CREDENTIALS(HttpStatus.BAD_REQUEST, "사용자 이름 또는 비밀번호가 올바르지 않습니다."),

    // --- Channel ---
    CHANNEL_NOT_FOUND(HttpStatus.NOT_FOUND, "채널을 찾을 수 없습니다."),
    PRIVATE_CHANNEL_UPDATE_NOT_ALLOWED(HttpStatus.BAD_REQUEST, "PRIVATE 채널은 수정할 수 없습니다."),

    // --- Message ---
    MESSAGE_NOT_FOUND(HttpStatus.NOT_FOUND, "메시지를 찾을 수 없습니다."),

    // --- ReadStatus ---
    READ_STATUS_NOT_FOUND(HttpStatus.NOT_FOUND, "읽음 상태를 찾을 수 없습니다."),
    DUPLICATE_READ_STATUS(HttpStatus.BAD_REQUEST, "이미 읽음 상태가 존재합니다."),
    PRIVATE_CHANNEL_READ_STATUS_NOT_ALLOWED(HttpStatus.BAD_REQUEST, "PRIVATE 채널에는 읽음 상태를 생성할 수 없습니다."),

    // --- UserStatus ---
    USER_STATUS_NOT_FOUND(HttpStatus.NOT_FOUND, "사용자 상태를 찾을 수 없습니다."),
    DUPLICATE_USER_STATUS(HttpStatus.BAD_REQUEST, "이미 사용자 상태가 존재합니다."),

    // --- BinaryContent ---
    BINARY_CONTENT_NOT_FOUND(HttpStatus.NOT_FOUND, "첨부파일을 찾을 수 없습니다.");


    private final HttpStatus status;
    private final String message;

    @Override
    public String getType() {
        return "BUSINESS";
    }
}
