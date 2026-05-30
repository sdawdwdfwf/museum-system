package com.mu.controller;

import cn.dev33.satoken.annotation.SaCheckDisable;
import cn.dev33.satoken.annotation.SaCheckLogin;
import com.mu.annotation.Log;
import com.mu.pojo.dto.Result;
import com.mu.service.FileService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;

import java.io.IOException;

/** 文件接口 */
@RestController
@RequestMapping("/common")
@RequiredArgsConstructor
public class CommonController {

    private final FileService fileService;

    /** 上传文件 */
    @Log(operation = "文件上传", target = "文件管理")
    @SaCheckLogin
    @SaCheckDisable("upload")
    @PostMapping("/files/upload")
    public Result<String> upload(@RequestParam MultipartFile file) {
        return Result.ok(fileService.upload(file));
    }

    /** 访问文件 */
    @GetMapping("/files/{bucket}/{key}")
    public void getFile(@PathVariable String bucket, @PathVariable String key,
                        HttpServletResponse response) throws IOException {
        ResponseInputStream<GetObjectResponse> object = fileService.getObject(bucket, key);
        response.setContentType(object.response().contentType());
        object.transferTo(response.getOutputStream());
    }
}
