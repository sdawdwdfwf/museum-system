package com.mu.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.mu.pojo.dto.CreatePunishmentTypeReq;
import com.mu.pojo.dto.PageQuery;
import com.mu.pojo.dto.PageResult;
import com.mu.pojo.dto.PunishReq;
import com.mu.pojo.dto.Result;
import com.mu.pojo.entity.PunishmentType;
import com.mu.pojo.entity.UserPunishment;
import com.mu.service.PunishmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** 处罚接口 */
@RestController
@RequestMapping("/punishments")
@SaCheckRole("super_admin")
@RequiredArgsConstructor
public class PunishmentController {

    private final PunishmentService punishmentService;

    /** 处罚类型列表 */
    @GetMapping("/types")
    public Result<List<PunishmentType>> listTypes() {
        return Result.ok(punishmentService.listTypes());
    }

    /** 新增处罚类型 */
    @PostMapping("/types")
    public Result<Void> createType(@Valid @RequestBody CreatePunishmentTypeReq req) {
        punishmentService.createType(req);
        return Result.ok();
    }

    /** 删除处罚类型 */
    @DeleteMapping("/types/{id}")
    public Result<Void> deleteType(@PathVariable Integer id) {
        punishmentService.deleteType(id);
        return Result.ok();
    }

    /** 用户处罚 */
    @PostMapping
    public Result<Void> punish(@Valid @RequestBody PunishReq req) {
        punishmentService.punish(req);
        return Result.ok();
    }

    /** 处罚记录列表 */
    @GetMapping
    public Result<PageResult<UserPunishment>> listPunishments(@Valid PageQuery req) {
        return Result.ok(punishmentService.listPunishments(req));
    }

    /** 撤销处罚 */
    @PutMapping("/{id}/revoke")
    public Result<Void> revoke(@PathVariable Long id) {
        punishmentService.revoke(id);
        return Result.ok();
    }
}
