package com.mu.service.impl;

import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import com.mu.mapper.CollectionRelicMapper;
import com.mu.mapper.UserCollectionFolderMapper;
import com.mu.pojo.dto.UpdateFolderReq;
import com.mu.pojo.entity.CollectionRelic;
import com.mu.pojo.entity.CulturalRelic;
import com.mu.pojo.entity.UserCollectionFolder;
import com.mu.service.CollectionService;
import com.mu.service.CulturalRelicService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CollectionServiceImpl extends ServiceImpl<UserCollectionFolderMapper, UserCollectionFolder> implements CollectionService {

    private final CollectionRelicMapper collectionRelicMapper;
    private final CulturalRelicService culturalRelicService;

    @Override
    @Transactional
    public void addRelic(Long folderId, Long relicId) {
        collectionRelicMapper.insert(new CollectionRelic().setFolderId(folderId).setRelicId(relicId));
    }

    @Override
    public List<CulturalRelic> getRelics(Long folderId) {
        List<CollectionRelic> rels = collectionRelicMapper.selectListByQuery(QueryWrapper.create()
                .where("folder_id = ?", folderId));
        if (rels == null || rels.isEmpty()) {
            return Collections.emptyList();
        }
        List<Long> relicIds = rels.stream().map(CollectionRelic::getRelicId).toList();
        return relicIds.isEmpty() ? List.of() : culturalRelicService.listByIds(relicIds);
    }

    @Override
    public void updateFolder(Long folderId, UpdateFolderReq req) {
        UserCollectionFolder folder = new UserCollectionFolder().setId(folderId);
        if (req.getFolderName() != null) {
            folder.setFolderName(req.getFolderName());
        }
        if (req.getDescription() != null) {
            folder.setDescription(req.getDescription());
        }
        if (req.getIsPublic() != null) {
            folder.setIsPublic(req.getIsPublic());
        }
        this.updateById(folder);
    }
}
