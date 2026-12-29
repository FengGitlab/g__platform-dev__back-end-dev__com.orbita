/**
 * Copyright (c) 2012
 */
package com.orbita.geoserver.geoutils.view;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
@JsonInclude(Include.NON_NULL)
public class OperationResult implements Serializable {

    public final static String SUCCESS = "100000";

    public final static String FAILURE = "999999";

    public enum OPERATION_RESULT_TYPE {
        success,

        warning,

        failure,

        confirm
    }

    private String type;

    private String code;

    private String message;

    private Object data;

    public static OperationResult buildSuccessResult(String message, Object data) {
        return new OperationResult(OPERATION_RESULT_TYPE.success, message, data, SUCCESS);
    }

    public static OperationResult buildSuccessResult() {
        return new OperationResult(OPERATION_RESULT_TYPE.success, null, null, SUCCESS);
    }

    public static OperationResult buildSuccessResult(String message) {
        return new OperationResult(OPERATION_RESULT_TYPE.success, message, null, SUCCESS);
    }

    public static OperationResult buildSuccessResult(Object data) {
        return new OperationResult(OPERATION_RESULT_TYPE.success, "success", data, SUCCESS);
    }

    public static OperationResult buildWarningResult(String message, Object data) {
        return new OperationResult(OPERATION_RESULT_TYPE.warning, message, data, SUCCESS);
    }

    public static OperationResult buildFailureResult(String message) {
        return new OperationResult(OPERATION_RESULT_TYPE.failure, message, null, FAILURE);
    }

    public static OperationResult buildFailureResult(String message, Object data) {
        return new OperationResult(OPERATION_RESULT_TYPE.failure, message, data, FAILURE);
    }

    public static OperationResult buildConfirmResult(String message, Object data) {
        return new OperationResult(OPERATION_RESULT_TYPE.confirm, message, data, FAILURE);
    }

    public static OperationResult buildConfirmResult(String message) {
        return new OperationResult(OPERATION_RESULT_TYPE.confirm, message, null, FAILURE);
    }

    public OperationResult(OPERATION_RESULT_TYPE type, String message, Object data, String code) {
        this.type = type.name();
        this.message = message;
        this.data = data;
        this.code = code;
    }
}
