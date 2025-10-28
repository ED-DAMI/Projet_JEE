package org.dami.formationservice.entity;

import jakarta.persistence.*;
import org.dami.formationservice.enmus.TypeContenu;

@Entity
public class Section {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titre;

    @Enumerated(EnumType.STRING)
    private TypeContenu typeContenu;

    private String contenu; // texte, lien vidéo, ou URL image

    @ManyToOne
    @JoinColumn(name = "chapitre_id")
    private Chapitre chapitre;


}
