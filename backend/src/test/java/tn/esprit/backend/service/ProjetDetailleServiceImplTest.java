package tn.esprit.backend.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.repository.ProjetDetailleRepository;
import tn.esprit.backend.repository.ProjetRepository;
import tn.esprit.backend.service.impl.ProjetDetailleServiceImpl;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjetDetailleServiceImplTest {

    @Mock ProjetDetailleRepository projetDetailleRepository;
    @Mock ProjetRepository projetRepository;
    @InjectMocks ProjetDetailleServiceImpl service;

    private final ProjetDetaille detail =
            ProjetDetaille.builder().id(1L).description("CI/CD").technologie("Jenkins").build();

    @Test
    void addAndUpdateReturnTheSavedDetail() {
        ProjetDetaille input = ProjetDetaille.builder().description("CI/CD").build();
        when(projetDetailleRepository.save(input)).thenReturn(detail);

        assertSame(detail, service.addProjetDetaille(input));
        assertSame(detail, service.updateProjetDetaille(input));
    }

    @Test
    void deleteRemovesOnlyTheGivenId() {
        service.deleteProjetDetaille(1L);

        verify(projetDetailleRepository).deleteById(1L);
        verifyNoMoreInteractions(projetDetailleRepository);
    }

    @Test
    void getByIdReturnsNullWhenUnknown() {
        when(projetDetailleRepository.findById(1L)).thenReturn(Optional.of(detail));
        when(projetDetailleRepository.findById(99L)).thenReturn(Optional.empty());

        assertSame(detail, service.getProjetDetailleById(1L));
        assertNull(service.getProjetDetailleById(99L));
    }

    @Test
    void listsAllDetailsOrOnlyThoseOfAProjet() {
        ProjetDetaille other = ProjetDetaille.builder().id(2L).build();
        when(projetDetailleRepository.findAll()).thenReturn(List.of(detail, other));
        when(projetDetailleRepository.findByProjetId(8L)).thenReturn(List.of(detail));

        assertEquals(List.of(detail, other), service.getAllProjetsDetailles());
        assertEquals(List.of(detail), service.getProjetDetaillesByProjet(8L));
    }

    @Test
    void assignToProjetSetsTheLinkAndSaves() {
        Projet devops = Projet.builder().id(8L).sujet("DevOps").build();
        when(projetDetailleRepository.findById(1L)).thenReturn(Optional.of(detail));
        when(projetRepository.findById(8L)).thenReturn(Optional.of(devops));
        when(projetDetailleRepository.save(detail)).thenReturn(detail);

        assertSame(devops, service.assignProjetDetailleToProjet(1L, 8L).getProjet());
    }
}
