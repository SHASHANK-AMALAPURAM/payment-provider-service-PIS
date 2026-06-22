package com.hulkhiretech.payments.pojo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class MyRequest {

    @JsonProperty("k1")
    private String k1;

    @JsonProperty("k2")
    private String k2;

    @JsonProperty("k3")
    private boolean k3;

    @JsonProperty("k4")
    private int k4;
}