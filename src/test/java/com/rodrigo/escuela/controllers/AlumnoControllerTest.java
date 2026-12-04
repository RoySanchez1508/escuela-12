package com.rodrigo.escuela.controllers;

import com.rodrigo.escuela.dto.alumnos.AlumnosRequest;
import com.rodrigo.escuela.dto.alumnos.AlumnosResponse;
import com.rodrigo.escuela.exceptions.EntidadRelacionadaException;
import com.rodrigo.escuela.exceptions.RecursoNoEncontradoException;
import com.rodrigo.escuela.services.alumnos.AlumnoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AlumnoController.class)
public class AlumnoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private AlumnoService alumnoService;

    @Test
    void registrar_debeRetornar201_cuandoDatosSonValidos() throws Exception {
        // Arrange
        AlumnosRequest request = new AlumnosRequest(
                "Carlos", "Gonzalez", "Ramirez");
        AlumnosResponse response = new AlumnosResponse(
                1L, "Carlos Gonzalez Ramirez",
                "carlos.gonzalez@alumnos.com", "2021392790",
                "03/12/2026", List.of(), new BigDecimal("8.50"));

        when(alumnoService.registrar(any(AlumnosRequest.class))).thenReturn(response);

        // Act + Assert
        mockMvc.perform(post("/api/alumnos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nombre").value("Carlos Gonzalez Ramirez"));
    }

    @Test
    void registrar_debeRetornar400_cuandoElNombreEsMuyCorto() throws Exception {
        // Arrange: "Ab" viola @Size(min = 5) del AlumnosRequest
        AlumnosRequest request = new AlumnosRequest(
                "Ab", "Gonzalez", "Ramirez");

        // Act + Assert
        mockMvc.perform(post("/api/alumnos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(alumnoService, never()).registrar(any());
    }

    @Test
    void obtenerPorId_debeRetornar404_cuandoElAlumnoNoExiste() throws Exception {
        // Arrange
        when(alumnoService.obtenerPorId(99L))
                .thenThrow(new RecursoNoEncontradoException("Alumno no encontrado con id: 99"));

        // Act + Assert
        mockMvc.perform(get("/api/alumnos/{id}", 99L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Alumno no encontrado con id: 99"));
    }

    @Test
    void obtenerPorId_debeRetornar400_cuandoElIdEsNegativo() throws Exception {
        // El @Positive del CrudController rechaza esto antes de llegar al service
        mockMvc.perform(get("/api/alumnos/{id}", -1L))
                .andExpect(status().isBadRequest());

        verify(alumnoService, never()).obtenerPorId(any());
    }

    // ---------- listar() ----------

    private AlumnosResponse responseCarlos() {
        return new AlumnosResponse(
                1L, "Carlos Gonzalez Ramirez",
                "carlos.gonzalez@alumnos.com", "2021392790",
                "03/12/2026", List.of(), new BigDecimal("8.50"));
    }

    @Test
    void listar_debeRetornar200_cuandoExistenAlumnos() throws Exception {
        // Arrange
        when(alumnoService.listar()).thenReturn(List.of(responseCarlos(), responseCarlos()));

        // Act + Assert
        mockMvc.perform(get("/api/alumnos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void listar_debeRetornar500_cuandoFallaelRepositorio() throws Exception {
        // Arrange
        when(alumnoService.listar()).thenThrow(new RuntimeException("fallo de base de datos"));

        // Act + Assert
        mockMvc.perform(get("/api/alumnos"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.detail").value(
                        "Error interno del servidor. Contacte al administrador."));
    }

    // ---------- actualizar() ----------

    @Test
    void actualizar_debeRetornar200_cuandoDatosSonValidos() throws Exception {
        // Arrange
        when(alumnoService.actualizar(any(AlumnosRequest.class), anyLong()))
                .thenReturn(responseCarlos());

        // Act + Assert
        mockMvc.perform(put("/api/alumnos/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new AlumnosRequest("Carlos", "Gonzalez", "Ramirez"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void actualizar_debeRetornar400_cuandoElNombreEsMuyCorto() throws Exception {
        // Act + Assert
        mockMvc.perform(put("/api/alumnos/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new AlumnosRequest("Ab", "Gonzalez", "Ramirez"))))
                .andExpect(status().isBadRequest());

        verify(alumnoService, never()).actualizar(any(), anyLong());
    }

    // ---------- eliminar() ----------

    @Test
    void eliminar_debeRetornar204_cuandoElAlumnoExiste() throws Exception {
        // Act + Assert
        mockMvc.perform(delete("/api/alumnos/{id}", 1L))
                .andExpect(status().isNoContent());

        verify(alumnoService).eliminar(1L);
    }

    @Test
    void eliminar_debeRetornar404_cuandoElAlumnoNoExiste() throws Exception {
        // Arrange
        org.mockito.Mockito.doThrow(new RecursoNoEncontradoException(
                        "Alumno no encontrado con id: 99"))
                .when(alumnoService).eliminar(org.mockito.ArgumentMatchers.anyLong());

        // Act + Assert
        mockMvc.perform(delete("/api/alumnos/{id}", 99L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Alumno no encontrado con id: 99"));
    }

    @Test
    void eliminar_debeRetornar409_cuandoElAlumnoTieneInscripciones() throws Exception {
        // Arrange
        org.mockito.Mockito.doThrow(new EntidadRelacionadaException(
                        "No se puede eliminar el alumno ya que: tiene inscripciones asignadas "))
                .when(alumnoService).eliminar(org.mockito.ArgumentMatchers.anyLong());

        // Act + Assert
        mockMvc.perform(delete("/api/alumnos/{id}", 1L))
                .andExpect(status().isConflict());
    }
}
