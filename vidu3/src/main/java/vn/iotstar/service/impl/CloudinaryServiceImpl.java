package vn.iotstar.service.impl;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import vn.iotstar.service.CloudinaryService;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class CloudinaryServiceImpl implements CloudinaryService {

    private final Cloudinary cloudinary;

    @Value("${cloudinary.cloud-name:}")
    private String cloudName;

    @Value("${cloudinary.api-key:}")
    private String apiKey;

    @Value("${cloudinary.api-secret:}")
    private String apiSecret;

    @Override
    public String uploadImage(MultipartFile file, String folder) {
        if (file == null || file.isEmpty()) {
            return null;
        }

        if (isCloudinaryConfigured()) {
            try {
                Map<?, ?> uploadResult = cloudinary.uploader().upload(
                        file.getBytes(),
                        ObjectUtils.asMap("folder", folder, "resource_type", "image")
                );
                Object secureUrl = uploadResult.get("secure_url");
                if (secureUrl != null) {
                    return secureUrl.toString();
                }
            } catch (IOException ex) {
                throw new IllegalStateException("Upload ảnh lên Cloudinary thất bại: " + ex.getMessage(), ex);
            }
        }

        return saveLocally(file, folder);
    }

    private boolean isCloudinaryConfigured() {
        return StringUtils.hasText(cloudName)
                && StringUtils.hasText(apiKey)
                && StringUtils.hasText(apiSecret)
                && !"your-cloud-name".equalsIgnoreCase(cloudName)
                && !"fdfdfdf".equalsIgnoreCase(cloudName);
    }

    private String saveLocally(MultipartFile file, String folder) {
        try {
            String original = file.getOriginalFilename();
            String ext = "";
            if (original != null && original.contains(".")) {
                ext = original.substring(original.lastIndexOf('.'));
            }
            String fileName = UUID.randomUUID() + ext;
            Path targetDir = Paths.get("uploads", folder).toAbsolutePath().normalize();
            Files.createDirectories(targetDir);
            Path targetFile = targetDir.resolve(fileName);
            file.transferTo(targetFile.toFile());
            log.info("Cloudinary chưa cấu hình thực tế - đã lưu ảnh local tại: {}", targetFile);
            return "/uploads/" + folder + "/" + fileName;
        } catch (IOException ex) {
            throw new IllegalStateException("Không thể lưu file ảnh: " + ex.getMessage(), ex);
        }
    }
}
