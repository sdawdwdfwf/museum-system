package com.mu.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.mu.annotation.Log;
import com.mu.pojo.dto.Result;
import com.mu.pojo.dto.UpdateFolderReq;
import com.mu.pojo.entity.CulturalRelic;
import com.mu.pojo.entity.UserCollectionFolder;
import com.mu.service.CollectionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** 收藏夹接口 */
@RestController
@RequestMapping("/collections")
@SaCheckLogin
@RequiredArgsConstructor
public class CollectionController {

    private final CollectionService collectionService;

    /** 获取收藏夹列表 */
    @GetMapping
    public Result<List<UserCollectionFolder>> list() {
        return Result.ok(collectionService.list());
    }

    /** 修改收藏夹信息 */
    @Log(operation = "修改收藏夹", target = "收藏管理")
    @PutMapping("/{folderId}")
    public Result<Void> update(@PathVariable Long folderId, @Valid @RequestBody UpdateFolderReq req) {
        collectionService.updateFolder(folderId, req);
        return Result.ok();
    }

    /** 收藏文物 */
    @Log(operation = "收藏文物", target = "收藏管理")
    @PostMapping("/{folderId}/relics/{relicId}")
    public Result<Void> addRelic(@PathVariable Long folderId, @PathVariable Long relicId) {
        collectionService.addRelic(folderId, relicId);
        return Result.ok();
    }

    /** 获取收藏夹内文物列表 */
    @GetMapping("/{folderId}/relics")
    public Result<List<CulturalRelic>> relics(@PathVariable Long folderId) {
        return Result.ok(collectionService.getRelics(folderId));
    }
}
