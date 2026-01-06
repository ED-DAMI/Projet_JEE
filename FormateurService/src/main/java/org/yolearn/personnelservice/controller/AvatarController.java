package org.yolearn.personnelservice.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.yolearn.personnelservice.entities.User;
import org.yolearn.personnelservice.repository.UserRepository;
import org.yolearn.personnelservice.service.CloudinaryService;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/avatar")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class AvatarController {

    private final CloudinaryService cloudinaryService;
    private final UserRepository userRepository;

    /**
     * Upload d'avatar avec authentification JWT
     */
    @PostMapping("/upload")
    public ResponseEntity<Map<String, Object>> uploadAvatar(
            @RequestParam("file") MultipartFile file,
            Authentication authentication) {

        Map<String, Object> response = new HashMap<>();

        try {
            // Récupérer l'email depuis le token JWT
            String email = getEmailFromAuthentication(authentication);

            log.info("=== DÉBUT UPLOAD ===");
            log.info("Utilisateur authentifié: {}", email);
            log.info("Fichier reçu: {}", file.getOriginalFilename());
            log.info("Taille: {} bytes", file.getSize());

            // Trouver l'utilisateur
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé: " + email));

            log.info("Utilisateur trouvé: {} {}", user.getFirstName(), user.getLastName());

            // Supprimer l'ancienne image si elle existe
            if (user.getImageUrl() != null && !user.getImageUrl().contains("default.png")) {
                log.info("Suppression ancienne image: {}", user.getImageUrl());
                cloudinaryService.deleteImage(user.getImageUrl());
            }

            // Upload vers Cloudinary
            log.info("Upload vers Cloudinary...");
            String imageUrl = cloudinaryService.uploadImage(file);
            log.info("✅ Image uploadée: {}", imageUrl);

            // Mettre à jour la base de données
            user.setImageUrl(imageUrl);
            userRepository.save(user);
            log.info("✅ Base de données mise à jour");

            // Réponse de succès
            response.put("success", true);
            response.put("message", "Avatar mis à jour avec succès");
            response.put("imageUrl", imageUrl);
            response.put("user", Map.of(
                    "id", user.getId(),
                    "email", user.getEmail(),
                    "firstName", user.getFirstName(),
                    "lastName", user.getLastName()
            ));

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("❌ ERREUR: {}", e.getMessage(), e);

            response.put("success", false);
            response.put("message", "Erreur: " + e.getMessage());
            response.put("imageUrl", null);

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Supprimer l'avatar avec authentification JWT
     */
    @DeleteMapping("/delete")
    public ResponseEntity<Map<String, Object>> deleteAvatar(Authentication authentication) {

        Map<String, Object> response = new HashMap<>();

        try {
            String email = getEmailFromAuthentication(authentication);

            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

            // Supprimer l'image de Cloudinary
            if (user.getImageUrl() != null && !user.getImageUrl().contains("default.png")) {
                cloudinaryService.deleteImage(user.getImageUrl());
            }

            // Remettre l'avatar par défaut
            user.setImageUrl("/avatars/default.png");
            userRepository.save(user);

            response.put("success", true);
            response.put("message", "Avatar supprimé avec succès");
            response.put("imageUrl", "/avatars/default.png");

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Erreur suppression: {}", e.getMessage());

            response.put("success", false);
            response.put("message", "Erreur: " + e.getMessage());

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Récupérer l'avatar actuel avec authentification JWT
     */
    @GetMapping("/current")
    public ResponseEntity<Map<String, Object>> getCurrentAvatar(Authentication authentication) {

        Map<String, Object> response = new HashMap<>();

        try {
            String email = getEmailFromAuthentication(authentication);

            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

            response.put("success", true);
            response.put("imageUrl", user.getImageUrl());
            response.put("user", Map.of(
                    "email", user.getEmail(),
                    "firstName", user.getFirstName(),
                    "lastName", user.getLastName()
            ));

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Erreur: " + e.getMessage());

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }

    /**
     * Extraire l'email depuis le token JWT
     */
    private String getEmailFromAuthentication(Authentication authentication) {
        if (authentication == null) {
            throw new RuntimeException("Non authentifié");
        }

        // Le token JWT Keycloak contient l'email dans le claim "email" ou "preferred_username"
        if (authentication.getPrincipal() instanceof Jwt jwt) {
            // Essayer d'abord "email"
            String email = jwt.getClaimAsString("email");
            if (email != null) {
                return email;
            }
            // Sinon essayer "preferred_username"
            email = jwt.getClaimAsString("preferred_username");
            if (email != null) {
                return email;
            }
        }

        // Fallback sur le nom d'utilisateur
        return authentication.getName();
    }
}