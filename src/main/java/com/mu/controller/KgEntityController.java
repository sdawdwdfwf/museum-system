package com.mu.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.mu.pojo.dto.KgEntityReq;
import com.mu.pojo.dto.Result;
import com.mu.pojo.entity.KgEntity;
import com.mu.service.KgEntityService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/** 知识图谱实体管理接口 */
@RestController
@RequestMapping("/kg/entities")
@RequiredArgsConstructor
public class KgEntityController {

    private final KgEntityService kgEntityService;

    /** 添加实体 */
    @SaCheckRole("data_admin")
    @PostMapping
    public Result<Void> addKgEntity(@Valid @RequestBody KgEntityReq req) {
        kgEntityService.addKgEntity(req);
        return Result.ok();
    }

    /** 修改实体 */
    @SaCheckRole("data_admin")
    @PutMapping("/{id}")
    public Result<Void> updateKgEntity(@PathVariable Long id, @Valid @RequestBody KgEntityReq req) {
        kgEntityService.updateKgEntity(id, req);
        return Result.ok();
    }

    /** 删除实体 */
    @SaCheckRole("data_admin")
    @DeleteMapping("/{id}")
    public Result<Void> deleteKgEntity(@PathVariable Long id) {
        kgEntityService.deleteKgEntity(id);
        return Result.ok();
    }

    /** 查询实体详情 */
    @SaCheckRole("data_admin")
    @GetMapping("/{id}")
    public Result<KgEntity> getKgEntity(@PathVariable Long id) {
        return Result.ok(kgEntityService.getById(id));
    }
}