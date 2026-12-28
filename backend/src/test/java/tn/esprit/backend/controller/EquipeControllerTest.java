package tn.esprit.backend.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.service.IEquipeService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class EquipeControllerTest {

    @Mock IEquipeService service;
    private MockMvc mvc;

    private final Equipe saved = Equipe.builder().id(1L).nom("Backend").build();

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(new EquipeController(service)).build();
    }

    @Test
    void addReadsTheBodyAndReturnsTheSavedObject() throws Exception {
        when(service.addEquipe(any())).thenReturn(saved);

        mvc.perform(post("/equipe/add").contentType(MediaType.APPLICATION_JSON).content("{\"nom\":\"Backend\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nom").value("Backend"));

        ArgumentCaptor<Equipe> body = ArgumentCaptor.forClass(Equipe.class);
        verify(service).addEquipe(body.capture());
        assertEquals("Backend", body.getValue().getNom());
    }

    @Test
    void updateReadsTheBodyAndReturnsTheSavedObject() throws Exception {
        when(service.updateEquipe(any())).thenReturn(saved);

        mvc.perform(put("/equipe/update").contentType(MediaType.APPLICATION_JSON).content("{\"id\":1,\"nom\":\"Backend\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Backend"));

        ArgumentCaptor<Equipe> body = ArgumentCaptor.forClass(Equipe.class);
        verify(service).updateEquipe(body.capture());
        assertEquals(1L, body.getValue().getId());
    }

    @Test
    void deleteUsesTheIdFromTheUrl() throws Exception {
        mvc.perform(delete("/equipe/delete/1")).andExpect(status().isOk());

        verify(service).deleteEquipe(1L);
    }

    @Test
    void getReturnsTheObjectOrAnEmptyBody() throws Exception {
        when(service.getEquipeById(1L)).thenReturn(saved);
        when(service.getEquipeById(99L)).thenReturn(null);

        mvc.perform(get("/equipe/get/1")).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(1));
        mvc.perform(get("/equipe/get/99")).andExpect(status().isOk()).andExpect(content().string(""));
    }

    @Test
    void allReturnsTheList() throws Exception {
        when(service.getAllEquipes()).thenReturn(List.of(saved));

        mvc.perform(get("/equipe/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].nom").value("Backend"));
    }

    @Test
    void byEntrepriseFiltersOnTheEntrepriseId() throws Exception {
        when(service.getEquipesByEntreprise(5L)).thenReturn(List.of(saved));

        mvc.perform(get("/equipe/by-entreprise/5")).andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void assignEndpointsPassTheIdsInTheRightOrder() throws Exception {
        when(service.assignEquipeToEntreprise(1L, 5L)).thenReturn(saved);
        when(service.assignEquipeToProjet(1L, 8L)).thenReturn(saved);

        mvc.perform(put("/equipe/assign-entreprise/1/5")).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(1));
        mvc.perform(put("/equipe/assign-projet/1/8")).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void addKeepsTheLinkToTheEntreprise() throws Exception {
        when(service.addEquipe(any())).thenReturn(saved);

        mvc.perform(post("/equipe/add").contentType(MediaType.APPLICATION_JSON)
                .content("{\"nom\":\"Backend\",\"specialite\":\"Java\",\"entreprise\":{\"id\":5}}")).andExpect(status().isOk());

        ArgumentCaptor<Equipe> body = ArgumentCaptor.forClass(Equipe.class);
        verify(service).addEquipe(body.capture());
        assertEquals("Java", body.getValue().getSpecialite());
        assertEquals(5L, body.getValue().getEntreprise().getId());
    }

    @Test
    void onlyTheFrontendOriginsAreAllowed() throws Exception {
        mvc.perform(get("/equipe/all").header("Origin", "http://localhost:30080")).andExpect(status().isOk());
        mvc.perform(get("/equipe/all").header("Origin", "http://evil.example")).andExpect(status().isForbidden());
    }
}
