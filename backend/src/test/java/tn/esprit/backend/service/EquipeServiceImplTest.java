package tn.esprit.backend.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.repository.EntrepriseRepository;
import tn.esprit.backend.repository.EquipeRepository;
import tn.esprit.backend.repository.ProjetRepository;
import tn.esprit.backend.service.impl.EquipeServiceImpl;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EquipeServiceImplTest {

    @Mock EquipeRepository equipeRepository;
    @Mock EntrepriseRepository entrepriseRepository;
    @Mock ProjetRepository projetRepository;
    @InjectMocks EquipeServiceImpl service;

    private final Equipe backend =
            Equipe.builder().id(1L).nom("Backend").specialite("Java").projets(new ArrayList<>()).build();

    @Test
    void addAndUpdateReturnTheSavedEquipe() {
        Equipe input = Equipe.builder().nom("Backend").build();
        when(equipeRepository.save(input)).thenReturn(backend);

        assertSame(backend, service.addEquipe(input));
        assertSame(backend, service.updateEquipe(input));
    }

    @Test
    void deleteRemovesOnlyTheGivenId() {
        service.deleteEquipe(1L);

        verify(equipeRepository).deleteById(1L);
        verifyNoMoreInteractions(equipeRepository);
    }

    @Test
    void getByIdReturnsNullWhenUnknown() {
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(backend));
        when(equipeRepository.findById(99L)).thenReturn(Optional.empty());

        assertSame(backend, service.getEquipeById(1L));
        assertNull(service.getEquipeById(99L));
    }

    @Test
    void listsAllEquipesOrOnlyThoseOfAnEntreprise() {
        Equipe other = Equipe.builder().id(2L).nom("Frontend").build();
        when(equipeRepository.findAll()).thenReturn(List.of(backend, other));
        when(equipeRepository.findByEntrepriseId(5L)).thenReturn(List.of(backend));

        assertEquals(List.of(backend, other), service.getAllEquipes());
        assertEquals(List.of(backend), service.getEquipesByEntreprise(5L));
    }

    @Test
    void assignToEntrepriseSetsTheLinkAndSaves() {
        Entreprise esprit = Entreprise.builder().id(5L).nom("ESPRIT").build();
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(backend));
        when(entrepriseRepository.findById(5L)).thenReturn(Optional.of(esprit));
        when(equipeRepository.save(backend)).thenReturn(backend);

        assertSame(esprit, service.assignEquipeToEntreprise(1L, 5L).getEntreprise());
    }

    @Test
    void assignToProjetAddsItToTheExistingProjets() {
        Projet existing = Projet.builder().id(7L).sujet("Web").build();
        Projet added = Projet.builder().id(8L).sujet("DevOps").build();
        backend.getProjets().add(existing);
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(backend));
        when(projetRepository.findById(8L)).thenReturn(Optional.of(added));
        when(equipeRepository.save(backend)).thenReturn(backend);

        assertEquals(List.of(existing, added), service.assignEquipeToProjet(1L, 8L).getProjets());
    }
}
