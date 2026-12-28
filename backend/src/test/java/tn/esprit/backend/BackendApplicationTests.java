package tn.esprit.backend;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.repository.EntrepriseRepository;
import tn.esprit.backend.repository.EquipeRepository;
import tn.esprit.backend.repository.ProjetDetailleRepository;
import tn.esprit.backend.repository.ProjetRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Starts the whole application on an in-memory H2 database. */
@SpringBootTest
@Transactional
class BackendApplicationTests {

    @Autowired EntrepriseRepository entreprises;
    @Autowired EquipeRepository equipes;
    @Autowired ProjetRepository projets;
    @Autowired ProjetDetailleRepository details;

    @Test
    void findsOnlyTheEquipesOfTheGivenEntreprise() {
        Entreprise esprit = entreprises.save(Entreprise.builder().nom("ESPRIT").build());
        Entreprise other = entreprises.save(Entreprise.builder().nom("Other").build());
        Equipe backend = equipes.save(Equipe.builder().nom("Backend").entreprise(esprit).build());
        equipes.save(Equipe.builder().nom("Frontend").entreprise(other).build());

        assertEquals(List.of(backend), equipes.findByEntrepriseId(esprit.getId()));
    }

    @Test
    void findsOnlyTheDetailsOfTheGivenProjet() {
        Projet devops = projets.save(Projet.builder().sujet("DevOps").build());
        Projet web = projets.save(Projet.builder().sujet("Web").build());
        ProjetDetaille cicd = details.save(ProjetDetaille.builder().description("CI/CD").projet(devops).build());
        details.save(ProjetDetaille.builder().description("UI").projet(web).build());

        assertEquals(List.of(cicd), details.findByProjetId(devops.getId()));
    }

    @Test
    void mainStartsTheApplication() {
        assertDoesNotThrow(() -> BackendApplication.main(new String[]{"--server.port=0"}));
    }
}
