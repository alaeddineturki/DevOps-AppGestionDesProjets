package tn.esprit.backend.dto;

import tn.esprit.backend.entity.ProjetDetaille;

import java.time.LocalDate;

/** What the API accepts for a ProjetDetaille. The Projet is linked through /assign-projet. */
public record ProjetDetailleRequest(Long id, String description, String technologie, Double coutProvisoire,
                                    LocalDate dateDebut) {

    public ProjetDetaille toEntity() {
        ProjetDetaille detail = new ProjetDetaille();
        detail.setId(id);
        detail.setDescription(description);
        detail.setTechnologie(technologie);
        detail.setCoutProvisoire(coutProvisoire);
        detail.setDateDebut(dateDebut);
        return detail;
    }
}
