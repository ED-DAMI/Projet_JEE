package org.dami.formationservice.entity;

import jakarta.persistence.*;

import java.util.List;

@Entity
public class Chapitre {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titre;

    @ManyToOne
    @JoinColumn(name = "cours_id")
    private Cours cours;

    @OneToMany(mappedBy = "chapitre", cascade = CascadeType.ALL)
    private List<Section> sections;

}
