package tn.esprit.backend.dto;

import tn.esprit.backend.entity.Projet;

/** What the API accepts for a Projet. */
public record ProjetRequest(Long id, String sujet) {

    public Projet toEntity() {
        Projet projet = new Projet();
        projet.setId(id);
        projet.setSujet(sujet);
        return projet;
    }
}
