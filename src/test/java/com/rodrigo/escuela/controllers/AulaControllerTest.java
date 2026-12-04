package com.rodrigo.escuela.controllers;

import com.rodrigo.escuela.dto.aulas.AulasRequest;
import com.rodrigo.escuela.dto.aulas.AulasResponse;
import com.rodrigo.escuela.exceptions.RecursoNoEncontradoException;
import com.rodrigo.escuela.services.aulas.AulaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AulaController.class)
public class AulaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private AulaService aulaService;

    @Test
    void registrar_debeRetornar201_cuandoDatosSonValidos() throws Exception {
        // Arrange
        AulasRequest request = new AulasRequest("Aula 101", 30);
        AulasResponse response = new AulasResponse(1L, "Aula 101", 30);

        when(aulaService.registrar(any(AulasRequest.class))).thenReturn(response);

        // Act + Assert
        mockMvc.perform(post("/api/aulas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nombre").value("Aula 101"));
    }

    @Test
    void registrar_debeRetornar400_cuandoElNombreEsMuyCorto() throws Exception {
        // Arrange: "A1" viola @Size(min = 5) del AulasRequest
        AulasRequest request = new AulasRequest("A1", 30);

        // Act + Assert
        mockMvc.perform(post("/api/aulas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(aulaService, never()).registrar(any());
    }

    @Test
    void registrar_debeRetornar400_cuandoLaCapacidadNoEsPositiva() throws Exception {
        // Arrange: 0 viola @Positive de la capacidad
        AulasRequest request = new AulasRequest("Aula 101", 0);

        // Act + Assert
        mockMvc.perform(post("/api/aulas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(aulaService, never()).registrar(any());
    }

    @Test
    void obtenerPorId_debeRetornar404_cuandoElAulaNoExiste() throws Exception {
        // Arrange
        when(aulaService.obtenerPorId(99L))
                .thenThrow(new RecursoNoEncontradoException("Aula no encontrado con id: 99"));

        // Act + Assert
        mockMvc.perform(get("/api/aulas/{id}", 99L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Aula no encontrado con id: 99"));
    }

    @Test
    void obtenerPorId_debeRetornar400_cuandoElIdEsNegativo() throws Exception {
        // El @Positive del CrudController rechaza esto antes de llegar al service
        mockMvc.perform(get("/api/aulas/{id}", -1L))
                .andExpect(status().isBadRequest());

        verify(aulaService, never()).obtenerPorId(any());
    }

    // ---------- listar() ----------

    private AulasResponse responseAula101() {
        return new AulasResponse(1L, "Aula 101", 30);
    }

    @Test
    void listar_debeRetornar200_cuandoExistenAulas() throws Exception {
        // Arrange
        when(aulaService.listar()).thenReturn(List.of(responseAula101(), responseAula101()));

        // Act + Assert
        mockMvc.perform(get("/api/aulas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void listar_debeRetornar500_cuandoFallaelRepositorio() throws Exception {
        // Arrange
        when(aulaService.listar()).thenThrow(new RuntimeException("fallo de base de datos"));

        // Act + Assert
        mockMvc.perform(get("/api/aulas"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.detail").value(
                        "Error interno del servidor. Contacte al administrador."));
    }

    // ---------- actualizar() ----------

    @Test
    void actualizar_debeRetornar200_cuandoDatosSonValidos() throws Exception {
        // Arrange
        when(aulaService.actualizar(any(AulasRequest.class), anyLong()))
                .thenReturn(responseAula101());

        // Act + Assert
        mockMvc.perform(put("/api/aulas/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AulasRequest("Aula 101", 30))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Aula 101"));
    }

    @Test
    void actualizar_debeRetornar400_cuandoLaCapacidadNoEsPositiva() throws Exception {
        // Act + Assert
        mockMvc.perform(put("/api/aulas/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AulasRequest("Aula 101", 0))))
                .andExpect(status().isBadRequest());

        verify(aulaService, never()).actualizar(any(), anyLong());
    }

    // ---------- eliminar() ----------

    @Test
    void eliminar_debeRetornar204_cuandoElAulaExiste() throws Exception {
        // Act + Assert
        mockMvc.perform(delete("/api/aulas/{id}", 1L))
                .andExpect(status().isNoContent());

        verify(aulaService).eliminar(1L);
    }

    @Test
    void eliminar_debeRetornar404_cuandoElAulaNoExiste() throws Exception {
        // Arrange
        org.mockito.Mockito.doThrow(new RecursoNoEncontradoException(
                        "Aula no encontrado con id: 99"))
                .when(aulaService).eliminar(org.mockito.ArgumentMatchers.anyLong());

        // Act + Assert
        mockMvc.perform(delete("/api/aulas/{id}", 99L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Aula no encontrado con id: 99"));
    }
}
