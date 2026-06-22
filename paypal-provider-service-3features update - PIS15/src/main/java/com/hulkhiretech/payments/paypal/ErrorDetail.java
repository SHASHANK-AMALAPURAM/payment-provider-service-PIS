package com.hulkhiretech.payments.paypal;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ErrorDetail {

    private String field;
    private String location;
    private String issue;
    private String description;
}