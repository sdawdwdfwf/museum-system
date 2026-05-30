package com.mu.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaCheckPermission;
import com.mu.annotation.Log;
import com.mu.pojo.dto.CulturalRelicQueryReq;
import com.mu.pojo.dto.CulturalRelicReq;
import com.mu.pojo.dto.PageResult;
import com.mu.pojo.dto.RelicExportReq;
import com.mu.pojo.dto.Result;
import com.mu.pojo.entity.CulturalRelic;
import com.mu.pojo.vo.RelicDetailVo;
import com.mu.service.CulturalRelicService;

import java.util.Map;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

/** 文物接口 */
@RestController
@RequestMapping("/relics")
@RequiredArgsConstructor
public class CulturalRelicController {

    private final CulturalRelicService culturalRelicService;

    /** 查询文物列表（支持多维度筛选和排序） */
    @GetMapping("/list")
    public Result<PageResult<CulturalRelic>> list(@Valid @ModelAttribute CulturalRelicQueryReq req) {
        return Result.ok(culturalRelicService.page(req));
    }

    /** 获取文物详情 */
    @GetMapping("/{id}")
    public Result<RelicDetailVo> detail(@PathVariable Long id) {
        return Result.ok(culturalRelicService.getDetailVo(id));
    }

    /** 获取文物详情（含知识图谱关联实体） */
    @GetMapping("/{id}/detail")
    public Result<Map<String, Object>> detailWithKg(@PathVariable Long id) {
        return Result.ok(culturalRelicService.getDetailWithKg(id));
    }

    /** 根据多个文物ID获取详情列表（文物对比） */
    @PostMapping("/batch")
    public Result<List<CulturalRelic>> batch(@RequestBody List<Long> ids) {
        return Result.ok(culturalRelicService.listByIds(ids));
    }

    /** 获取相关文物推荐 */
    @GetMapping("/{id}/related")
    public Result<List<CulturalRelic>> related(@PathVariable Long id) {
        return Result.ok(culturalRelicService.getRelated(id));
    }

    /** 点赞/取消点赞文物 */
    @SaCheckLogin
    @PostMapping("/{id}/like")
    public Result<Void> like(@PathVariable Long id) {
        culturalRelicService.like(id);
        return Result.ok();
    }

    /** 导出文物数据（CSV/JSON） */
    @PostMapping("/export")
    public void export(@Valid @RequestBody RelicExportReq req, HttpServletResponse response) throws IOException {
        byte[] data = culturalRelicService.batchExport(req.getIds(), req.getFormat());
        String ext = "json".equalsIgnoreCase(req.getFormat()) ? "json" : "csv";
        response.setContentType("application/octet-stream");
        response.setHeader("Content-Disposition", "attachment; filename=" +
                URLEncoder.encode("relics." + ext, StandardCharsets.UTF_8));
        response.getOutputStream().write(data);
    }

    /** 新增文物 */
    @Log(operation = "新增文物", target = "文物管理")
    @SaCheckPermission("relic:create")
    @PostMapping
    public Result<Void> addCulturalRelic(@Valid @RequestBody CulturalRelicReq req) {
        culturalRelicService.addCulturalRelic(req);
        return Result.ok();
    }

    /** 修改文物数据 */
    @Log(operation = "修改文物", target = "文物管理")
    @SaCheckPermission("relic:update")
    @PutMapping("/{id}")
    public Result<Void> updateCulturalRelic(@PathVariable Long id, @Valid @RequestBody CulturalRelicReq req) {
        culturalRelicService.updateCulturalRelic(id, req);
        return Result.ok();
    }

    /** 删除文物数据 */
    @Log(operation = "删除文物", target = "文物管理")
    @SaCheckPermission("relic:delete")
    @DeleteMapping("/{id}")
    public Result<Void> deleteCulturalRelic(@PathVariable Long id) {
        culturalRelicService.deleteCulturalRelic(id);
        return Result.ok();
    }

    /** 批量导入（CSV/JSON格式） */
    @Log(operation = "批量导入文物", target = "文物管理")
    @SaCheckPermission("relic:import")
    @PostMapping("/import")
    public Result<Void> batchImport(@RequestParam("file") MultipartFile file) {
        culturalRelicService.batchImport(file);
        return Result.ok();
    }
}
