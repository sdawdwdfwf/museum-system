package com.mu.pojo.dto;

import lombok.Data;

@Data
public class UpdateFolderReq {

    private String folderName;
    private String description;
    private Integer isPublic;
}
