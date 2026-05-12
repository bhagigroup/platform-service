package com.dolphin.platform.request;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class Msg91VerifyRequest {
	private String authkey;
    @JsonProperty("access-token")
    private String accessToken;

    public Msg91VerifyRequest(String authkey, String accessToken) {
        this.authkey = authkey;
        this.accessToken = accessToken;
    }
}
