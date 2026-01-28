package org.dami.formation.dto;

import java.time.LocalDate;

// On utilise un Record (Java 17+) pour faire simple et immuable
public record FormationDashboardDTO(
        Long id,
        String titre,
        String image,
        String categorieName,
        double prix,
        boolean publier,
        LocalDate derniereMiseAJour,
        long nbInscrits,
        double noteMoyenne,
        double chiffreAffaires,
        double tauxCompletion
) {}
