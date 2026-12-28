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
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.service.IProjetService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class ProjetControllerTest {

    @Mock IProjetService service;
    private MockMvc mvc;

    private final Projet saved = Projet.builder().id(1L).sujet("DevOps").build();

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(new ProjetController(service)).build();
    }

    @Test
    void addReadsTheBodyAndReturnsTheSavedObject() throws Exception {
        when(service.addProjet(any())).thenReturn(saved);

        mvc.perform(post("/projet/add").contentType(MediaType.APPLICATION_JSON).content("{\"sujet\":\"DevOps\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.sujet").value("DevOps"));

        ArgumentCaptor<Projet> body = ArgumentCaptor.forClass(Projet.class);
        verify(service).addProjet(body.capture());
        assertEquals("DevOps", body.getValue().getSujet());
    }

    @Test
    void updateReadsTheBodyAndReturnsTheSavedObject() throws Exception {
        when(service.updateProjet(any())).thenReturn(saved);

        mvc.perform(put("/projet/update").contentType(MediaType.APPLICATION_JSON).content("{\"id\":1,\"sujet\":\"DevOps\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sujet").value("DevOps"));

        ArgumentCaptor<Projet> body = ArgumentCaptor.forClass(Projet.class);
        verify(service).updateProjet(body.capture());
        assertEquals(1L, body.getValue().getId());
    }

    @Test
    void deleteUsesTheIdFromTheUrl() throws Exception {
        mvc.perform(delete("/projet/delete/1")).andExpect(status().isOk());

        verify(service).deleteProjet(1L);
    }

    @Test
    void getReturnsTheObjectOrAnEmptyBody() throws Exception {
        when(service.getProjetById(1L)).thenReturn(saved);
        when(service.getProjetById(99L)).thenReturn(null);

        mvc.perform(get("/projet/get/1")).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(1));
        mvc.perform(get("/projet/get/99")).andExpect(status().isOk()).andExpect(content().string(""));
    }

    @Test
    void allReturnsTheList() throws Exception {
        when(service.getAllProjets()).thenReturn(List.of(saved));

        mvc.perform(get("/projet/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].sujet").value("DevOps"));
    }
}
