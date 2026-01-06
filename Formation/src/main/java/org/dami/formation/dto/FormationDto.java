package org.dami.formation.dto;

import java.time.LocalDate;

public record FormationDto(
        Long id,
        String titre,
        String description,
        String niveau,
        String image,
        LocalDate derniereMiseAJour,
        double prix,
        boolean publier,
        String categorie // Le nom directement ici
) {
}
