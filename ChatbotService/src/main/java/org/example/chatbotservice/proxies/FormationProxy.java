package org.example.chatbotservice.proxies;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.List;
import java.util.Map;

/**
 * Ce proxy communique avec le microservice FORMATION via Eureka.
 */
@FeignClient(name = "FORMATION") // Eureka fera la liaison automatiquement sur le port 8082
public interface FormationProxy {

    /**
     * Récupère toutes les formations avec leurs cours, chapitres et sections.
     * On utilise Map<String, Object> pour que Feign puisse reconstruire
     * toute la structure JSON imbriquée envoyée par ton collègue.
     */
    @GetMapping("/api/formations")
    List<Map<String, Object>> getAllFormations();

    /**
     * Récupère les détails d'une formation spécifique par son ID.
     */
    @GetMapping("/api/formations/{id}")
    Map<String, Object> getFormationById(@PathVariable("id") long id);
}