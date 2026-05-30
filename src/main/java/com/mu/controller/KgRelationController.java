package com.mu.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.mu.annotation.Log;
import com.mu.pojo.dto.KgRelationReq;
import com.mu.pojo.dto.Result;
import com.mu.pojo.entity.KgRelation;
import com.mu.service.KgRelationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/** 知识图谱关系管理接口 */
@RestController
@RequestMapping("/kg/relations")
@RequiredArgsConstructor
public class KgRelationController {

    private final KgRelationService kgRelationService;

    /** 添加关系 */
    @Log(operation = "添加关系", target = "知识图谱")
    @SaCheckPermission("kg:relation-create")
    @PostMapping
    public Result<Void> addKgRelation(@Valid @RequestBody KgRelationReq req) {
        kgRelationService.addKgRelation(req);
        return Result.ok();
    }

    /** 修改关系 */
    @Log(operation = "修改关系", target = "知识图谱")
    @SaCheckPermission("kg:relation-update")
    @PutMapping("/{id}")
    public Result<Void> updateKgRelation(@PathVariable Long id, @Valid @RequestBody KgRelationReq req) {
        kgRelationService.updateKgRelation(id, req);
        return Result.ok();
    }

    /** 删除关系 */
    @Log(operation = "删除关系", target = "知识图谱")
    @SaCheckPermission("kg:relation-delete")
    @DeleteMapping("/{id}")
    public Result<Void> deleteKgRelation(@PathVariable Long id) {
        kgRelationService.deleteKgRelation(id);
        return Result.ok();
    }

    /** 查询关系详情 */
    @SaCheckPermission("kg:relation-query")
    @GetMapping("/{id}")
    public Result<KgRelation> getKgRelation(@PathVariable Long id) {
        return Result.ok(kgRelationService.getById(id));
    }
}