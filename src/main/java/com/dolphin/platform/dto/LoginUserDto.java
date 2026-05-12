package com.dolphin.platform.dto;

import lombok.Data;

@Data
public class LoginUserDto {
	private String username;
    private String password;
    private String mobile;
    private String otp;
    private String token;
}
