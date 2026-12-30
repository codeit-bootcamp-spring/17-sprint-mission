package com.sprint.mission.discodeit.exception;

import org.springframework.http.HttpStatus;

public interface ErrorCode {

    String name();
    HttpStatus getStatus();
    String getMessage();
    String getType();
}
