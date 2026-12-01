package com.example.blog_new.service.impl;

import com.example.blog_new.config.minio.MinioConfig;
import com.example.blog_new.service.IMinioService;
import io.minio.BucketExistsArgs;
import io.minio.GetObjectArgs;
import io.minio.GetPresignedObjectUrlArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.StatObjectArgs;
import io.minio.http.Method;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class MinioService implements IMinioService {

    private final MinioClient minioClient;
    private final MinioConfig minioConfig;

    public MinioService(MinioClient minioClient, MinioConfig minioConfig) {
        this.minioClient = minioClient;
        this.minioConfig = minioConfig;
    }

    /**
     * 上传文件到 MinIO
     * @param file 上传的文件
     * @return 文件对象名（objectName），长度短且永不过期，适合入库持久化
     */
    @Override
    public String uploadFile(MultipartFile file) {
        try {
            String bucketName = minioConfig.getBucketName();
            ensureBucket(bucketName);

            // UUID 重命名避免冲突，avatar/ 前缀归档；无扩展名时兜底 .jpg
            String extension = ".jpg";
            String originalFilename = file.getOriginalFilename();
            if (originalFilename != null && originalFilename.lastIndexOf('.') > -1) {
                extension = originalFilename.substring(originalFilename.lastIndexOf('.'));
            }
            String objectName = "avatar/" + UUID.randomUUID() + extension;

            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucketName)
                            .object(objectName)
                            .stream(file.getInputStream(), file.getSize(), -1)
                            .contentType(file.getContentType())
                            .build()
            );
            return objectName;
        } catch (Exception e) {
            throw new IllegalStateException("文件上传失败: " + e.getMessage(), e);
        }
    }

    /**
     * 生成预签名 GET 地址：桶保持 private 即可访问，链接 7 天后失效，
     * 因此每次展示头像时都应实时生成，不要入库长期保存。
     */
    @Override
    public String getPresignedUrl(String objectName) {
        try {
            return minioClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .method(Method.GET)
                            .bucket(minioConfig.getBucketName())
                            .object(objectName)
                            .expiry(7, TimeUnit.DAYS)
                            .build()
            );
        } catch (Exception e) {
            throw new IllegalStateException("生成文件访问地址失败: " + e.getMessage(), e);
        }
    }

    /**
     * 获取对象输入流，用于后端代理流式输出
     */
    @Override
    public InputStream getObject(String objectName) {
        try {
            return minioClient.getObject(
                    GetObjectArgs.builder()
                            .bucket(minioConfig.getBucketName())
                            .object(objectName)
                            .build()
            );
        } catch (Exception e) {
            throw new IllegalStateException("读取文件失败: " + e.getMessage(), e);
        }
    }

    /**
     * 获取对象 Content-Type
     */
    @Override
    public String getContentType(String objectName) {
        try {
            return minioClient.statObject(
                    StatObjectArgs.builder()
                            .bucket(minioConfig.getBucketName())
                            .object(objectName)
                            .build()
            ).contentType();
        } catch (Exception e) {
            return "application/octet-stream";
        }
    }

    // 桶不存在时自动创建
    private void ensureBucket(String bucketName) throws Exception {
        boolean exists = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build());
        if (!exists) {
            minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());
        }
    }
}
