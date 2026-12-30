package com.sprint.mission.discodeit.exception;

public class BusinessException extends ApplicationException {

    public BusinessException(BusinessErrorCode errorCode) {
        super(errorCode);
    }
}
