package com.mu.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.mu.pojo.dto.CulturalRelicQueryReq;
import com.mu.pojo.dto.CulturalRelicReq;
import com.mu.pojo.dto.PageResult;
import com.mu.pojo.dto.Result;
import com.mu.pojo.entity.CulturalRelic;
import com.mu.service.CulturalRelicService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

/** 文物管理接口 */
@RestController
@RequestMapping("/relics")
@RequiredArgsConstructor
public class CulturalRelicController {

    private final CulturalRelicService culturalRelicService;

    /** 新增文物 */
    @SaCheckRole("data_admin")
    @PostMapping
    public Result<Void> addCulturalRelic(@Valid @RequestBody CulturalRelicReq req) {
        culturalRelicService.addCulturalRelic(req);
        return Result.ok();
    }

    /** 修改文物数据 */
    @SaCheckRole("data_admin")
    @PutMapping("/{id}")
    public Result<Void> updateCulturalRelic(@PathVariable Long id, @Valid @RequestBody CulturalRelicReq req) {
        culturalRelicService.updateCulturalRelic(id, req);
        return Result.ok();
    }

    /** 删除文物数据 */
    @SaCheckRole("data_admin")
    @DeleteMapping("/{id}")
    public Result<Void> deleteCulturalRelic(@PathVariable Long id) {
        culturalRelicService.deleteCulturalRelic(id);
        return Result.ok();
    }

    /** 查询文物数据列表 */
    @SaCheckRole("data_admin")
    @GetMapping
    public Result<PageResult<CulturalRelic>> list(@Valid @ModelAttribute CulturalRelicQueryReq req) {
        return Result.ok(culturalRelicService.page(req));
    }

    /** 批量导入（CSV/JSON格式） */
    @SaCheckRole("data_admin")
    @PostMapping("/import")
    public Result<Void> batchImport(@RequestParam("file") MultipartFile file) {
        culturalRelicService.batchImport(file);
        return Result.ok();
    }

    /** 批量导出 */
    @SaCheckRole("data_admin")
    @GetMapping("/export")
    public void batchExport(@RequestParam(required = false) List<Long> ids, HttpServletResponse response) throws IOException {
        byte[] data = culturalRelicService.batchExport(ids);
        
        response.setContentType("application/octet-stream");
        response.setHeader("Content-Disposition", "attachment; filename=" + 
            URLEncoder.encode("cultural_relics.csv", StandardCharsets.UTF_8));
        response.setContentLength(data.length);
        response.getOutputStream().write(data);
        response.getOutputStream().flush();
    }
}