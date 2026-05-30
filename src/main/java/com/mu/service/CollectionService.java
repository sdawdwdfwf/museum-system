package com.mu.service;

import com.mybatisflex.core.service.IService;
import com.mu.pojo.dto.UpdateFolderReq;
import com.mu.pojo.entity.CulturalRelic;
import com.mu.pojo.entity.UserCollectionFolder;

import java.util.List;

public interface CollectionService extends IService<UserCollectionFolder> {

    void addRelic(Long folderId, Long relicId);

    void updateFolder(Long folderId, UpdateFolderReq req);

    List<CulturalRelic> getRelics(Long folderId);
}
