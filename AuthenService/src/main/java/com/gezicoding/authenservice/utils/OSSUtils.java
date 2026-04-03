package com.gezicoding.authenservice.utils;

import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import cn.hutool.core.util.StrUtil;
import io.minio.GetPresignedObjectUrlArgs;
import io.minio.MinioClient;
import io.minio.http.Method;
import lombok.SneakyThrows;

@Service
public class OSSUtils {
    @Autowired
    private MinioClient minioClient;

    @Value("${minio.url}")
    private String url;

    @SneakyThrows
    public String uploadFile(String bucketName, String fileName, Integer expiration) {
        String storeUrl = "";
        storeUrl = minioClient.getPresignedObjectUrl(GetPresignedObjectUrlArgs.builder()
                .method(Method.PUT)
                .bucket(bucketName)
                .object(fileName)
                .expiry(expiration, TimeUnit.SECONDS)
                .build());
        return storeUrl;
    }

    public String getFileUrl(String bucketName, String fileName) {
        return this.url + StrUtil.SLASH + bucketName + StrUtil.SLASH + fileName;
    }

}
