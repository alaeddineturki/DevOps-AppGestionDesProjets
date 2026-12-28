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
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.service.IEntrepriseService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class EntrepriseControllerTest {

    @Mock IEntrepriseService service;
    private MockMvc mvc;

    private final Entreprise saved = Entreprise.builder().id(1L).nom("ESPRIT").build();

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(new EntrepriseController(service)).build();
    }

    @Test
    void addReadsTheBodyAndReturnsTheSavedObject() throws Exception {
        when(service.addEntreprise(any())).thenReturn(saved);

        mvc.perform(post("/entreprise/add").contentType(MediaType.APPLICATION_JSON).content("{\"nom\":\"ESPRIT\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nom").value("ESPRIT"));

        ArgumentCaptor<Entreprise> body = ArgumentCaptor.forClass(Entreprise.class);
        verify(service).addEntreprise(body.capture());
        assertEquals("ESPRIT", body.getValue().getNom());
    }

    @Test
    void updateReadsTheBodyAndReturnsTheSavedObject() throws Exception {
        when(service.updateEntreprise(any())).thenReturn(saved);

        mvc.perform(put("/entreprise/update").contentType(MediaType.APPLICATION_JSON).content("{\"id\":1,\"nom\":\"ESPRIT\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("ESPRIT"));

        ArgumentCaptor<Entreprise> body = ArgumentCaptor.forClass(Entreprise.class);
        verify(service).updateEntreprise(body.capture());
        assertEquals(1L, body.getValue().getId());
    }

    @Test
    void deleteUsesTheIdFromTheUrl() throws Exception {
        mvc.perform(delete("/entreprise/delete/1")).andExpect(status().isOk());

        verify(service).deleteEntreprise(1L);
    }

    @Test
    void getReturnsTheObjectOrAnEmptyBody() throws Exception {
        when(service.getEntrepriseById(1L)).thenReturn(saved);
        when(service.getEntrepriseById(99L)).thenReturn(null);

        mvc.perform(get("/entreprise/get/1")).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(1));
        mvc.perform(get("/entreprise/get/99")).andExpect(status().isOk()).andExpect(content().string(""));
    }

    @Test
    void allReturnsTheList() throws Exception {
        when(service.getAllEntreprises()).thenReturn(List.of(saved));

        mvc.perform(get("/entreprise/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].nom").value("ESPRIT"));
    }
}
