package com.rodrigo.escuela.controllers;

import com.rodrigo.escuela.dto.maestros.MaestrosRequest;
import com.rodrigo.escuela.dto.maestros.MaestrosResponse;
import com.rodrigo.escuela.exceptions.RecursoNoEncontradoException;
import com.rodrigo.escuela.services.maestros.MaestroService;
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

@WebMvcTest(MaestroController.class)
public class MaestroControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private MaestroService maestroService;

    @Test
    void registrar_debeRetornar201_cuandoDatosSonValidos() throws Exception {
        // Arrange
        MaestrosRequest request = new MaestrosRequest(
                "Ossciel", "Acevedo", "Herrera", "ossciel.herrera@gmail.com", "5512345678");
        MaestrosResponse response = new MaestrosResponse(
                1L, "Ossciel Acevedo Herrera",
                "ossciel.herrera@gmail.com", "5512345678", List.of());

        when(maestroService.registrar(any(MaestrosRequest.class))).thenReturn(response);

        // Act + Assert
        mockMvc.perform(post("/api/maestros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nombre").value("Ossciel Acevedo Herrera"));
    }

    @Test
    void registrar_debeRetornar400_cuandoElNombreEsMuyCorto() throws Exception {
        // Arrange: "Ab" viola @Size(min = 5) del MaestrosRequest
        MaestrosRequest request = new MaestrosRequest(
                "Ab", "Acevedo", "Herrera", "ossciel.herrera@gmail.com", "5512345678");

        // Act + Assert
        mockMvc.perform(post("/api/maestros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(maestroService, never()).registrar(any());
    }

    @Test
    void registrar_debeRetornar400_cuandoElTelefonoNoSonDiezDigitos() throws Exception {
        // Arrange: "55-1234" viola @Pattern del telefono
        MaestrosRequest request = new MaestrosRequest(
                "Ossciel", "Acevedo", "Herrera", "ossciel.herrera@gmail.com", "55-1234");

        // Act + Assert
        mockMvc.perform(post("/api/maestros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(maestroService, never()).registrar(any());
    }

    @Test
    void obtenerPorId_debeRetornar404_cuandoElMaestroNoExiste() throws Exception {
        // Arrange
        when(maestroService.obtenerPorId(99L))
                .thenThrow(new RecursoNoEncontradoException("Maestro no encontrado con id: 99"));

        // Act + Assert
        mockMvc.perform(get("/api/maestros/{id}", 99L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Maestro no encontrado con id: 99"));
    }

    @Test
    void obtenerPorId_debeRetornar400_cuandoElIdEsNegativo() throws Exception {
        // El @Positive del CrudController rechaza esto antes de llegar al service
        mockMvc.perform(get("/api/maestros/{id}", -1L))
                .andExpect(status().isBadRequest());

        verify(maestroService, never()).obtenerPorId(any());
    }

    // ---------- listar() ----------

    private MaestrosResponse responseOssciel() {
        return new MaestrosResponse(
                1L, "Ossciel Acevedo Herrera",
                "ossciel.herrera@gmail.com", "5512345678", List.of());
    }

    @Test
    void listar_debeRetornar200_cuandoExistenMaestros() throws Exception {
        // Arrange
        when(maestroService.listar()).thenReturn(List.of(responseOssciel(), responseOssciel()));

        // Act + Assert
        mockMvc.perform(get("/api/maestros"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void listar_debeRetornar500_cuandoFallaelRepositorio() throws Exception {
        // Arrange
        when(maestroService.listar()).thenThrow(new RuntimeException("fallo de base de datos"));

        // Act + Assert
        mockMvc.perform(get("/api/maestros"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.detail").value(
                        "Error interno del servidor. Contacte al administrador."));
    }

    // ---------- actualizar() ----------

    @Test
    void actualizar_debeRetornar200_cuandoDatosSonValidos() throws Exception {
        // Arrange
        when(maestroService.actualizar(any(MaestrosRequest.class), anyLong()))
                .thenReturn(responseOssciel());

        // Act + Assert
        mockMvc.perform(put("/api/maestros/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new MaestrosRequest(
                                "Ossciel", "Acevedo", "Herrera",
                                "ossciel.herrera@gmail.com", "5512345678"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void actualizar_debeRetornar400_cuandoElTelefonoNoSonDiezDigitos() throws Exception {
        // Act + Assert
        mockMvc.perform(put("/api/maestros/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new MaestrosRequest(
                                "Ossciel", "Acevedo", "Herrera",
                                "ossciel.herrera@gmail.com", "55-1234"))))
                .andExpect(status().isBadRequest());

        verify(maestroService, never()).actualizar(any(), anyLong());
    }

    // ---------- eliminar() ----------

    @Test
    void eliminar_debeRetornar204_cuandoElMaestroExiste() throws Exception {
        // Act + Assert
        mockMvc.perform(delete("/api/maestros/{id}", 1L))
                .andExpect(status().isNoContent());

        verify(maestroService).eliminar(1L);
    }

    @Test
    void eliminar_debeRetornar404_cuandoElMaestroNoExiste() throws Exception {
        // Arrange
        org.mockito.Mockito.doThrow(new RecursoNoEncontradoException(
                        "Maestro no encontrado con id: 99"))
                .when(maestroService).eliminar(org.mockito.ArgumentMatchers.anyLong());

        // Act + Assert
        mockMvc.perform(delete("/api/maestros/{id}", 99L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Maestro no encontrado con id: 99"));
    }
}
