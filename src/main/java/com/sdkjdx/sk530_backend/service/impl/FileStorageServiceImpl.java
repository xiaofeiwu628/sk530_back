package com.sdkjdx.sk530_backend.service.impl;

import com.sdkjdx.sk530_backend.exception.FileStorageException;
import com.sdkjdx.sk530_backend.service.FileStorageService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Objects;
import java.util.UUID;

@Service
public class FileStorageServiceImpl implements FileStorageService {

    private final Path rootLocation;

    public FileStorageServiceImpl(@Value("${file.upload-dir}") String uploadDir) {
        this.rootLocation = Paths.get(uploadDir);
    }

    @Override
    @PostConstruct
    public void init() {
        try {
            Files.createDirectories(rootLocation);
        } catch (IOException e) {
            throw new FileStorageException("无法初始化存储位置", e);
        }
    }

    @Override
    public String store(MultipartFile file, String username) {
        if (file.isEmpty()) {
            throw new FileStorageException("无法存储空文件。");
        }

        String originalFilename = StringUtils.cleanPath(Objects.requireNonNull(file.getOriginalFilename()));
        if (originalFilename.isBlank()) {
            throw new FileStorageException("文件名不能为空");
        }

        // 检查路径遍历
        if (originalFilename.contains("..")) {
            throw new FileStorageException("文件名包含无效的路径序列 " + originalFilename);
        }

        String extension = StringUtils.getFilenameExtension(originalFilename);
        String nameWithoutExtension = originalFilename;
        if (extension != null) {
            nameWithoutExtension = originalFilename.substring(0, originalFilename.lastIndexOf('.'));
        }

        // 生成包含用户名和时间戳的文件名
        String timestamp = String.valueOf(System.currentTimeMillis());
        String storedFilename = nameWithoutExtension + "_" + username + "_" + timestamp;
        if (extension != null) {
            storedFilename += "." + extension;
        }

        try {
            Path destinationFile = this.rootLocation.resolve(storedFilename).normalize().toAbsolutePath();
            Path rootPath = this.rootLocation.normalize().toAbsolutePath();

            if (!destinationFile.startsWith(rootPath)) {
                throw new FileStorageException("无法将文件存储在当前目录之外。");
            }

            Files.copy(file.getInputStream(), destinationFile, StandardCopyOption.REPLACE_EXISTING);
            return storedFilename;
        } catch (IOException e) {
            throw new FileStorageException("存储文件失败 " + originalFilename, e);
        }
    }



    @Override
    public Path load(String filename) {
        return rootLocation.resolve(filename);
    }

    @Override
    public Resource loadAsResource(String filename) {
        try {
            Path file = load(filename);
            Resource resource = new UrlResource(file.toUri());
            if (resource.exists() || resource.isReadable()) {
                return resource;
            } else {
                throw new FileStorageException("无法读取文件: " + filename);
            }
        } catch (MalformedURLException e) {
            throw new FileStorageException("无法读取文件: " + filename, e);
        }
    }

    @Override
    public void delete(String filename) {
        if (filename == null || filename.isBlank()) {
            return;
        }
        try {
            Path file = load(filename);
            Files.deleteIfExists(file);
        } catch (IOException e) {
            // 可以记录日志，但不向上抛出异常，以免影响主业务流程
            System.err.println("删除文件失败: " + filename);
        }
    }
}
