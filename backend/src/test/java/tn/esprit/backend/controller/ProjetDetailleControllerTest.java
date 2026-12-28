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
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.service.IProjetDetailleService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class ProjetDetailleControllerTest {

    @Mock IProjetDetailleService service;
    private MockMvc mvc;

    private final ProjetDetaille saved = ProjetDetaille.builder().id(1L).description("CI/CD").build();

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(new ProjetDetailleController(service)).build();
    }

    @Test
    void addReadsTheBodyAndReturnsTheSavedObject() throws Exception {
        when(service.addProjetDetaille(any())).thenReturn(saved);

        mvc.perform(post("/projet-detaille/add").contentType(MediaType.APPLICATION_JSON).content("{\"description\":\"CI/CD\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.description").value("CI/CD"));

        ArgumentCaptor<ProjetDetaille> body = ArgumentCaptor.forClass(ProjetDetaille.class);
        verify(service).addProjetDetaille(body.capture());
        assertEquals("CI/CD", body.getValue().getDescription());
    }

    @Test
    void updateReadsTheBodyAndReturnsTheSavedObject() throws Exception {
        when(service.updateProjetDetaille(any())).thenReturn(saved);

        mvc.perform(put("/projet-detaille/update").contentType(MediaType.APPLICATION_JSON).content("{\"id\":1,\"description\":\"CI/CD\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value("CI/CD"));

        ArgumentCaptor<ProjetDetaille> body = ArgumentCaptor.forClass(ProjetDetaille.class);
        verify(service).updateProjetDetaille(body.capture());
        assertEquals(1L, body.getValue().getId());
    }

    @Test
    void deleteUsesTheIdFromTheUrl() throws Exception {
        mvc.perform(delete("/projet-detaille/delete/1")).andExpect(status().isOk());

        verify(service).deleteProjetDetaille(1L);
    }

    @Test
    void getReturnsTheObjectOrAnEmptyBody() throws Exception {
        when(service.getProjetDetailleById(1L)).thenReturn(saved);
        when(service.getProjetDetailleById(99L)).thenReturn(null);

        mvc.perform(get("/projet-detaille/get/1")).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(1));
        mvc.perform(get("/projet-detaille/get/99")).andExpect(status().isOk()).andExpect(content().string(""));
    }

    @Test
    void allReturnsTheList() throws Exception {
        when(service.getAllProjetsDetailles()).thenReturn(List.of(saved));

        mvc.perform(get("/projet-detaille/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].description").value("CI/CD"));
    }

    @Test
    void byProjetFiltersOnTheProjetId() throws Exception {
        when(service.getProjetDetaillesByProjet(8L)).thenReturn(List.of(saved));

        mvc.perform(get("/projet-detaille/by-projet/8")).andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void assignPassesTheIdsInTheRightOrder() throws Exception {
        when(service.assignProjetDetailleToProjet(1L, 8L)).thenReturn(saved);

        mvc.perform(put("/projet-detaille/assign-projet/1/8")).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(1));
    }
}
