package org.dami.formation.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class avis {
    @Id
    private long id;
    private String email;
    private long formationId;
    private String commentaire;

    public avis(long id, String email, long formationId, String commentaire) {
        this.id = id;
        this.email = email;
        this.formationId = formationId;
        this.commentaire = commentaire;
    }

    public avis() {
    }

    public long getId() {
        return id;
    }

    public avis setId(long id) {
        this.id = id;
        return this;
    }

    public String getEmail() {
        return email;
    }

    public avis setEmail(String email) {
        this.email = email;
        return this;
    }

    public long getFormationId() {
        return formationId;
    }

    public avis setFormationId(long formationId) {
        this.formationId = formationId;
        return this;
    }

    public String getCommentaire() {
        return commentaire;
    }

    public avis setCommentaire(String commentaire) {
        this.commentaire = commentaire;
        return this;
    }
}
