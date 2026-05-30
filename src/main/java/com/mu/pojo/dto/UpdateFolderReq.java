package com.mu.pojo.dto;

import lombok.Data;

@Data
public class UpdateFolderReq {

    /** 收藏夹名称 */
    private String folderName;

    /** 收藏夹简介 */
    private String description;

    /** 是否公开（1 是，0 否） */
    private Integer isPublic;
}
