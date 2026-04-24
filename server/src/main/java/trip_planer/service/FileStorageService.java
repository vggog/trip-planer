package trip_planer.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import trip_planer.exception.BadRequestException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class FileStorageService {

    @Value("${file.upload-dir:./uploads}")
    private String uploadDir;

    private static final String AVATAR_DIR = "avatars";
    private static final String TRIP_MEDIA_DIR = "trips";

    public String storeAvatar(MultipartFile file, Long userId) {
        return storeFile(file, AVATAR_DIR, String.valueOf(userId));
    }

    public String storeTripMedia(MultipartFile file, Long tripId) {
        return storeFile(file, TRIP_MEDIA_DIR, String.valueOf(tripId));
    }

    private String storeFile(MultipartFile file, String mainDir, String idDir) {
        if (file.isEmpty()) {
            throw new BadRequestException("File is empty");
        }

        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new BadRequestException("Only image files are allowed");
        }

        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }

        String fileName = UUID.randomUUID() + extension;

        try {
            Path uploadPath = Paths.get(uploadDir, mainDir, idDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            Path filePath = uploadPath.resolve(fileName);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            String relativePath = mainDir + "/" + idDir + "/" + fileName;
            log.info("File saved: {}", relativePath);

            return relativePath;

        } catch (IOException e) {
            log.error("Failed to save file: {}", originalFilename, e);
            throw new RuntimeException("Failed to save file", e);
        }
    }

    public String getFileUrl(String relativePath) {
        return "/uploads/" + relativePath;
    }

}