package com.mu.pojo.dto;

import lombok.Data;

@Data
public class RegisterReq {

    private String username;
    private String password;
    private String confirmPassword;
}
