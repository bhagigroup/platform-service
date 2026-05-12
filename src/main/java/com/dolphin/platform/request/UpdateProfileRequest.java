package com.dolphin.platform.request;

import lombok.Data;

@Data
public class UpdateProfileRequest {
	private String id;
    private String fullname;
    private String email;
}
