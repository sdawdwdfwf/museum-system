package com.mu.service;

import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;

public interface FileService {

    String upload(MultipartFile file);

    ResponseInputStream<GetObjectResponse> getObject(String bucket, String key);
}
