package tn.esprit.backend.dto;

import tn.esprit.backend.entity.Entreprise;

/** What the API accepts for an Entreprise, so clients never bind directly to the JPA entity. */
public record EntrepriseRequest(Long id, String nom, String adresse) {

    public Entreprise toEntity() {
        Entreprise entreprise = new Entreprise();
        entreprise.setId(id);
        entreprise.setNom(nom);
        entreprise.setAdresse(adresse);
        return entreprise;
    }
}
