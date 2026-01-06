package org.dami.formation.mapper;

import org.dami.formation.dto.FormationDto;
import org.dami.formation.entity.Formation;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface FormationMapper {
    // On mappe l'attribut 'nom' de l'objet Categorie vers le champ 'categorie' (String) du DTO
    @Mapping(source = "categorie.nom", target = "categorie")
    FormationDto toDto(Formation formation);

}
