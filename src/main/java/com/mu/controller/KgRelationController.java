package com.mu.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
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
    @SaCheckRole("data_admin")
    @PostMapping
    public Result<Void> addKgRelation(@Valid @RequestBody KgRelationReq req) {
        kgRelationService.addKgRelation(req);
        return Result.ok();
    }

    /** 修改关系 */
    @SaCheckRole("data_admin")
    @PutMapping("/{id}")
    public Result<Void> updateKgRelation(@PathVariable Long id, @Valid @RequestBody KgRelationReq req) {
        kgRelationService.updateKgRelation(id, req);
        return Result.ok();
    }

    /** 删除关系 */
    @SaCheckRole("data_admin")
    @DeleteMapping("/{id}")
    public Result<Void> deleteKgRelation(@PathVariable Long id) {
        kgRelationService.deleteKgRelation(id);
        return Result.ok();
    }

    /** 查询关系详情 */
    @SaCheckRole("data_admin")
    @GetMapping("/{id}")
    public Result<KgRelation> getKgRelation(@PathVariable Long id) {
        return Result.ok(kgRelationService.getById(id));
    }
}