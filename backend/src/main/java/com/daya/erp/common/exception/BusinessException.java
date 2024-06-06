package com.daya.erp.common.exception;

import org.springframework.http.HttpStatus;

public class BusinessException extends RuntimeException {
    private final HttpStatus status;
    private final String errorCode;

    public BusinessException(HttpStatus status, String errorCode, String message) {
        super(message);
        this.status = status;
        this.errorCode = errorCode;
    }

    public HttpStatus getStatus() { return status; }
    public String getErrorCode() { return errorCode; }
}
// common update on 2024-01-10
// common update on 2024-05-31
// common update on 2024-09-09
// common update on 2022-12-30
// common update on 2022-12-30
// common update on 2023-04-19
// common update on 2023-05-29
// common update on 2023-05-31
// common update on 2024-06-03
// common update on 2024-06-06
