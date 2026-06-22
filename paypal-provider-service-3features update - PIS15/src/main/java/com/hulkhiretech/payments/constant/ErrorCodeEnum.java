package com.hulkhiretech.payments.constant;

import lombok.Getter;

@Getter
public enum ErrorCodeEnum {

    GENERIC_ERROR("30000", "Generic error, please try after some time"),
    DIVISION_BY_ZERO("30001", "Val2 is zero, cannot perform division"),
    NAME_NULL("30002", "Name is null, cannot proceed"),
    UNABLE_TO_CONNECT_TO_PAYPAL("30003", "Unable to connect to PayPal, please try again later"),
    INVALID_PAYPAL_RESPONSE("30004", "Received invalid response from PayPal"),
    PAYPAL_ERROR("30005", "<Dynamically set based on Paypal error response>");

    private final String errorCode;
    private final String errorMessage;

    ErrorCodeEnum(String errorCode, String errorMessage) {
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
    }

}