package com.mu.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.mu.annotation.Log;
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
    @Log(operation = "添加实体", target = "知识图谱")
    @SaCheckPermission("kg:entity-create")
    @PostMapping
    public Result<Void> addKgEntity(@Valid @RequestBody KgEntityReq req) {
        kgEntityService.addKgEntity(req);
        return Result.ok();
    }

    /** 修改实体 */
    @Log(operation = "修改实体", target = "知识图谱")
    @SaCheckPermission("kg:entity-update")
    @PutMapping("/{id}")
    public Result<Void> updateKgEntity(@PathVariable Long id, @Valid @RequestBody KgEntityReq req) {
        kgEntityService.updateKgEntity(id, req);
        return Result.ok();
    }

    /** 删除实体 */
    @Log(operation = "删除实体", target = "知识图谱")
    @SaCheckPermission("kg:entity-delete")
    @DeleteMapping("/{id}")
    public Result<Void> deleteKgEntity(@PathVariable Long id) {
        kgEntityService.deleteKgEntity(id);
        return Result.ok();
    }

    /** 查询实体详情 */
    @SaCheckPermission("kg:entity-query")
    @GetMapping("/{id}")
    public Result<KgEntity> getKgEntity(@PathVariable Long id) {
        return Result.ok(kgEntityService.getById(id));
    }
}