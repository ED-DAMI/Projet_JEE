package org.dami.formationservice.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
public class Formation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titre;
    private String description;
    private String niveau; // Débutant, Intermédiaire, Avancé
    private String image; // image de couverture

    @OneToMany(mappedBy = "formation", cascade = CascadeType.ALL)
    private List<Cours> cours;
}
