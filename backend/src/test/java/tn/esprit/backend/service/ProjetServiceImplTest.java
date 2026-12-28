package tn.esprit.backend.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.repository.ProjetRepository;
import tn.esprit.backend.service.impl.ProjetServiceImpl;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjetServiceImplTest {

    @Mock ProjetRepository projetRepository;
    @InjectMocks ProjetServiceImpl service;

    private final Projet devops = Projet.builder().id(1L).sujet("DevOps").build();

    @Test
    void addAndUpdateReturnTheSavedProjet() {
        Projet input = Projet.builder().sujet("DevOps").build();
        when(projetRepository.save(input)).thenReturn(devops);

        assertSame(devops, service.addProjet(input));
        assertSame(devops, service.updateProjet(input));
    }

    @Test
    void deleteRemovesOnlyTheGivenId() {
        service.deleteProjet(1L);

        verify(projetRepository).deleteById(1L);
        verifyNoMoreInteractions(projetRepository);
    }

    @Test
    void getByIdReturnsNullWhenUnknown() {
        when(projetRepository.findById(1L)).thenReturn(Optional.of(devops));
        when(projetRepository.findById(99L)).thenReturn(Optional.empty());

        assertSame(devops, service.getProjetById(1L));
        assertNull(service.getProjetById(99L));
    }

    @Test
    void getAllReturnsEveryProjet() {
        when(projetRepository.findAll()).thenReturn(List.of(devops));

        assertEquals(List.of(devops), service.getAllProjets());
    }
}
