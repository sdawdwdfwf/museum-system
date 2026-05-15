package com.mu.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.mu.pojo.enums.PunishmentTypeEnum;
import com.mu.service.FileService;
import com.mu.service.PunishmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.IOException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FileServiceImpl implements FileService {

    private final S3Client s3Client;
    private final PunishmentService punishmentService;

    @Value("${app.domain}")
    private String domain;

    @Override
    public String upload(MultipartFile file) {
        long userId = StpUtil.getLoginIdAsLong();
        if (punishmentService.isPunished(userId, PunishmentTypeEnum.FILE_UPLOAD.getCode())) {
            throw new RuntimeException("您已被禁止上传文件");
        }
        String bucket = resolveBucket(file.getContentType());
        String key = UUID.randomUUID() + "-" + file.getOriginalFilename();
        try {
            s3Client.putObject(PutObjectRequest.builder()
                            .bucket(bucket)
                            .key(key)
                            .build(),
                    RequestBody.fromBytes(file.getBytes()));
        } catch (IOException e) {
            throw new RuntimeException("文件上传失败");
        }
        return domain + "/common/files/" + bucket + "/" + key;
    }

    @Override
    public ResponseInputStream<GetObjectResponse> getObject(String bucket, String key) {
        return s3Client.getObject(GetObjectRequest.builder()
                .bucket(bucket)
                .key(key)
                .build());
    }

    private String resolveBucket(String contentType) {
        if (contentType == null) {
            throw new RuntimeException("不支持的文件类型");
        }
        if (contentType.startsWith("image/")) {
            return "image";
        }
        if (contentType.startsWith("video/")) {
            return "video";
        }
        if (contentType.startsWith("audio/")) {
            return "audio";
        }
        throw new RuntimeException("不支持的文件类型");
    }
}
