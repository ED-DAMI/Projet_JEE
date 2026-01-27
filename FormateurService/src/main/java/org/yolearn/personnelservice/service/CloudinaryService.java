package org.yolearn.personnelservice.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class CloudinaryService {

    private final Cloudinary cloudinary;

    public String uploadImage(MultipartFile file) throws IOException {
        // Validation
        if (file.isEmpty()) {
            throw new IOException("Le fichier est vide");
        }

        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new IOException("Le fichier doit être une image");
        }

        if (file.getSize() > 5 * 1024 * 1024) {
            throw new IOException("L'image ne doit pas dépasser 5MB");
        }

        // Upload vers Cloudinary SANS transformation complexe
        // On fait juste un upload simple
        Map<String,Object> uploadResult = cloudinary.uploader().upload(file.getBytes(),
                ObjectUtils.asMap(
                        "folder", "yolearn/avatars",
                        "public_id", "user_" + UUID.randomUUID(),
                        "resource_type", "image"
                ));

        String imageUrl = (String) uploadResult.get("secure_url");
        log.info("✅ Image uploadée: {}", imageUrl);
        return imageUrl;
    }

    public void deleteImage(String imageUrl) {
        try {
            if (imageUrl == null || imageUrl.contains("default.png")) {
                return;
            }

            String publicId = extractPublicIdFromUrl(imageUrl);
            if (publicId != null) {
                cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
                log.info("✅ Image supprimée: {}", publicId);
            }
        } catch (Exception e) {
            log.error("Erreur suppression image: {}", e.getMessage());
        }
    }

    private String extractPublicIdFromUrl(String imageUrl) {
        try {
            String[] parts = imageUrl.split("/upload/");
            if (parts.length > 1) {
                String afterUpload = parts[1];
                // Enlever la version si présente (v123456/)
                if (afterUpload.matches("v\\d+/.*")) {
                    afterUpload = afterUpload.substring(afterUpload.indexOf("/") + 1);
                }
                // Enlever l'extension
                int lastDot = afterUpload.lastIndexOf(".");
                if (lastDot > 0) {
                    return afterUpload.substring(0, lastDot);
                }
                return afterUpload;
            }
        } catch (Exception e) {
            log.error("Erreur extraction public_id: {}", e.getMessage());
        }
        return null;
    }
}