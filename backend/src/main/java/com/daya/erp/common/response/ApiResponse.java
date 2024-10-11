package com.daya.erp.common.response;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {
    private boolean success;
    private String message;
    private T data;
    private String errorCode;

    public ApiResponse() {}

    public ApiResponse(boolean success, String message, T data, String errorCode) {
        this.success = success;
        this.message = message;
        this.data = data;
        this.errorCode = errorCode;
    }

    public static <T> ApiResponse<T> ok(String message, T data) {
        return new ApiResponse<T>(true, message, data, null);
    }

    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<T>(true, "Request processed successfully", data, null);
    }

    public static <T> ApiResponse<T> error(String message, String errorCode) {
        return new ApiResponse<T>(false, message, null, errorCode);
    }

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public T getData() { return data; }
    public void setData(T data) { this.data = data; }
    public String getErrorCode() { return errorCode; }
    public void setErrorCode(String errorCode) { this.errorCode = errorCode; }
}
// common update on 2023-03-02
// common update on 2023-08-11
// common update on 2023-08-29
// common update on 2023-11-09
// common update on 2024-01-14
// common update on 2024-04-29
// common update on 2024-05-20
// common update on 2024-07-11
// common update on 2024-08-16
// common update on 2023-03-25
// common update on 2023-07-13
// common update on 2023-07-29
// common update on 2023-10-18
// common update on 2023-10-18
// common update on 2023-11-19
// common update on 2024-07-24
// common update on 2024-10-11
