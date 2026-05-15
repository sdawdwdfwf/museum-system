package com.mu.pojo.vo;

import lombok.Data;

import java.util.List;

@Data
public class UserInfoVo {

    private Long id;
    private String username;
    private String nickname;
    private String avatarUrl;
    private String registerSource;
    private Integer status;
    private List<String> permissions;
}
