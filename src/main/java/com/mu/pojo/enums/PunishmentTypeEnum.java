package com.mu.pojo.enums;

import lombok.Getter;

@Getter
public enum PunishmentTypeEnum {

    COMMENT("ban_comment", "禁止评论"),
    FILE_UPLOAD("ban_upload", "禁止上传文件");

    private final String code;
    private final String name;

    PunishmentTypeEnum(String code, String name) {
        this.code = code;
        this.name = name;
    }
}
