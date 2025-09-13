package com.sdkjdx.sk530_backend.service;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;

public interface FileStorageService {
    /**
     * 初始化存储目录
     */
    void init();

    /**
     * 存储文件
     * @param file MultipartFile
     * @return 存储后的文件名 (唯一)
     */
    String store(MultipartFile file, String username);  // 添加用户名参数

    /**
     * 加载文件为路径
     * @param filename 文件名
     * @return Path
     */
    Path load(String filename);

    /**
     * 加载文件为资源
     * @param filename 文件名
     * @return Resource
     */
    Resource loadAsResource(String filename);

    /**
     * 删除文件
     * @param filename 文件名
     */
    void delete(String filename);
}
