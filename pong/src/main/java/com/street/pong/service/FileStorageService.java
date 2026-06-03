package com.street.pong.service;

import com.street.pong.exception.ErroArmazenamentoException;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

@Service
public class FileStorageService {

    @Value("${app.storage.path:./uploads}")
    private String storagePath;

    public String store(MultipartFile file, String subDir, String baseName) {
        String ext = resolveExtension(file);
        Path fullPath = Paths.get(storagePath, subDir, baseName + "." + ext);
        String relativePath = Paths.get(subDir, baseName + "." + ext).toString();

        try {
            Files.createDirectories(fullPath.getParent());
            Files.copy(file.getInputStream(), fullPath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new ErroArmazenamentoException("Erro ao salvar arquivo: " + e.getMessage(), e);
        }

        return relativePath;
    }

    public Path resolveFull(String relativePath) {
        return Paths.get(storagePath).resolve(relativePath);
    }

    public String detectContentType(Path path) {
        String filename = path.getFileName().toString().toLowerCase();
        if (filename.endsWith(".heic") || filename.endsWith(".heif")) return "image/heic";
        if (filename.endsWith(".jpg") || filename.endsWith(".jpeg")) return "image/jpeg";
        if (filename.endsWith(".png")) return "image/png";
        if (filename.endsWith(".webp")) return "image/webp";
        try {
            String probed = Files.probeContentType(path);
            return probed != null ? probed : "application/octet-stream";
        } catch (IOException e) {
            return "application/octet-stream";
        }
    }

    public void delete(@Nullable String relativePath) {
        if (relativePath == null) return;
        try {
            Files.deleteIfExists(Paths.get(storagePath).resolve(relativePath));
        } catch (IOException ignored) {
        }
    }

    private String resolveExtension(MultipartFile file) {
        String contentType = file.getContentType();
        if (contentType != null) {
            return switch (contentType.toLowerCase()) {
                case "image/heic", "image/heif" -> "heic";
                case "image/jpeg" -> "jpg";
                case "image/png" -> "png";
                case "image/webp" -> "webp";
                default -> extensionFromFilename(file.getOriginalFilename());
            };
        }
        return extensionFromFilename(file.getOriginalFilename());
    }

    private String extensionFromFilename(@Nullable String filename) {
        if (filename != null && filename.contains(".")) {
            return filename.substring(filename.lastIndexOf('.') + 1).toLowerCase();
        }
        return "bin";
    }
}
