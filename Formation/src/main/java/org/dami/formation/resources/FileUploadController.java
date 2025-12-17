package org.dami.formation.resources;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.*;

@RestController
@RequestMapping("/file")
public class FileUploadController {

    private final String UPLOAD_DIR = "uploads";

    // Injection du port n'est souvent plus nécessaire si on utilise ServletUriComponentsBuilder,
    // mais je le laisse pour respecter votre logique si besoin.
    @Value("${server.port}")
    private String serverPort;

    private static final List<String> ALLOWED_IMAGE_MIMES = Arrays.asList(
            "image/jpeg", "image/png", "image/gif", "image/bmp", "image/webp"
    );

    private static final List<String> ALLOWED_VIDEO_MIMES = Arrays.asList(
            "video/mp4", "video/webm", "video/ogg", "video/quicktime"
    );

    private static final List<String> ALLOWED_FILE_MIMES;
    static {
        List<String> allMimes = new ArrayList<>();
        allMimes.addAll(ALLOWED_IMAGE_MIMES);
        allMimes.addAll(ALLOWED_VIDEO_MIMES);
        ALLOWED_FILE_MIMES = Collections.unmodifiableList(allMimes);
    }

    @PostMapping("/upload")
    public ResponseEntity<?> uploadFile(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Veuillez sélectionner un fichier à uploader."));
        }

        String contentType = file.getContentType();
        String originalFileName = file.getOriginalFilename();

        if (!ALLOWED_FILE_MIMES.contains(contentType)) {
            return ResponseEntity.status(HttpStatus.UNSUPPORTED_MEDIA_TYPE)
                    .body(Map.of("error", "Type de fichier non autorisé. Types acceptés: " + String.join(", ", ALLOWED_FILE_MIMES)));
        }

        try {
            Path uploadPath = Paths.get(UPLOAD_DIR);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            String fileExtension = "";
            if (originalFileName != null && originalFileName.contains(".")) {
                fileExtension = originalFileName.substring(originalFileName.lastIndexOf("."));
            }

            String newFileName = UUID.randomUUID().toString() + fileExtension;
            Path filePath = uploadPath.resolve(newFileName);

            // Copie du fichier
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            String fileType;
            if (ALLOWED_IMAGE_MIMES.contains(contentType)) fileType = "IMAGE";
            else if (ALLOWED_VIDEO_MIMES.contains(contentType)) fileType = "VIDEO";
            else fileType = "UNKNOWN";

            // Construction de l'URL (Plus robuste avec ServletUriComponentsBuilder)
            // Cela génère http://localhost:8080/formation/api/file/{filename} automatiquement
            String fileUrl = ServletUriComponentsBuilder.fromCurrentContextPath()
                    .path("/formation/api/file/")
                    .path(newFileName)
                    .toUriString();

            return ResponseEntity.ok(Map.of("fileUrl", fileUrl, "fileType", fileType));

        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Erreur lors de l'upload du fichier: " + e.getMessage()));
        }
    }

    @GetMapping("/{filename}")
    public ResponseEntity<Resource> getFile(@PathVariable("filename") String filename) {
        try {
            Path filePath = Paths.get(UPLOAD_DIR).resolve(filename).normalize();
            Resource resource = new UrlResource(filePath.toUri());

            if (resource.exists() && resource.isReadable()) {
                // Détection du type MIME
                String contentType = Files.probeContentType(filePath);
                if (contentType == null) {
                    contentType = "application/octet-stream";
                }

                return ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(contentType))
                        .body(resource);
            } else {
                return ResponseEntity.notFound().build();
            }

        } catch (MalformedURLException e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().build();
        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
