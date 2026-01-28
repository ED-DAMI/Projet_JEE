package org.dami.formation.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class Avis {
    @Id
    private Long id;
    private String userEmail;
    private long formationId;
    private float Note;
    private String commentaire;

    public Avis(Long id, String userEmail, long formationId, String commentaire) {
        this.id = id;
        this.userEmail = userEmail;
        this.formationId = formationId;
        this.commentaire = commentaire;
    }

    public Avis() {
    }



    public Avis setId(long id) {
        this.id = id;
        return this;
    }

    public Avis setId(Long id) {
        this.id = id;
        return this;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public Avis setUserEmail(String userEmail) {
        this.userEmail = userEmail;
        return this;
    }

    public long getFormationId() {
        return formationId;
    }

    public Avis setFormationId(long formationId) {
        this.formationId = formationId;
        return this;
    }

    public String getCommentaire() {
        return commentaire;
    }

    public Avis setCommentaire(String commentaire) {
        this.commentaire = commentaire;
        return this;
    }
}
