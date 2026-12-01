package com.example.blog_new.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;

public interface IMinioService {
    /**
     * 上传文件
     * @param file 上传的文件
     * @return 文件在 MinIO 中的对象名（objectName），建议入库持久化
     */
    String uploadFile(MultipartFile file);

    /**
     * 根据对象名生成预签名访问地址
     * @param objectName 文件对象名
     * @return 带签名参数的临时可访问 URL（桶无需开启公开读）
     */
    String getPresignedUrl(String objectName);

    /**
     * 获取对象输入流，用于后端代理流式输出（文章内嵌图等）
     * @param objectName 文件对象名
     * @return 文件输入流，调用方负责关闭
     */
    InputStream getObject(String objectName);

    /**
     * 获取对象的 Content-Type
     */
    String getContentType(String objectName);
}
