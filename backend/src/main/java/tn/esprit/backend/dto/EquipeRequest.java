package tn.esprit.backend.dto;

import tn.esprit.backend.entity.Equipe;

/** What the API accepts for an Equipe, with an optional link to its Entreprise. */
public record EquipeRequest(Long id, String nom, String specialite, EntrepriseRequest entreprise) {

    public Equipe toEntity() {
        Equipe equipe = new Equipe();
        equipe.setId(id);
        equipe.setNom(nom);
        equipe.setSpecialite(specialite);
        if (entreprise != null) {
            equipe.setEntreprise(entreprise.toEntity());
        }
        return equipe;
    }
}
