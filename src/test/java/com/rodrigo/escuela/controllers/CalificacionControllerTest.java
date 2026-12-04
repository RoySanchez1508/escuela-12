package com.rodrigo.escuela.controllers;

import com.rodrigo.escuela.dto.calificaciones.CalificacionesRequest;
import com.rodrigo.escuela.dto.calificaciones.CalificacionesResponse;
import com.rodrigo.escuela.dto.datos.DatosAlumno;
import com.rodrigo.escuela.dto.datos.DatosGrupo;
import com.rodrigo.escuela.dto.datos.DatosInscripcion;
import com.rodrigo.escuela.exceptions.ConflictoException;
import com.rodrigo.escuela.exceptions.RecursoNoEncontradoException;
import com.rodrigo.escuela.services.calificaciones.CalificacionService;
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

@WebMvcTest(CalificacionController.class)
public class CalificacionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private CalificacionService calificacionService;

    private CalificacionesResponse responseNueveCinco() {
        return new CalificacionesResponse(
                1L,
                new DatosInscripcion(
                        new DatosAlumno("Carlos Gonzalez Ramirez", "2021392790",
                                "carlos.gonzalez@alumnos.com", "11/01/2026"),
                        new DatosGrupo("Historia", "Ossciel Acevedo Herrera", "Aula 101", "2026-01"),
                        "03/12/2026"),
                new BigDecimal("9.5"),
                "03/12/2026");
    }

    private CalificacionesRequest requestValido() {
        return new CalificacionesRequest(1L, new BigDecimal("9.5"));
    }

    // ---------- registrar() ----------

    @Test
    void registrar_datosValidos_registraCalificacion() throws Exception {
        // Arrange
        when(calificacionService.registrar(any(CalificacionesRequest.class)))
                .thenReturn(responseNueveCinco());

        // Act + Assert
        mockMvc.perform(post("/api/calificacion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestValido())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.calificacion").value(9.5))
                .andExpect(jsonPath("$.inscripcion.alumno.matricula").value("2021392790"));
    }

    @Test
    void registrar_inscripcionYaCalificada_lanzaConflictoException() throws Exception {
        // Arrange: una calificacion por inscripcion
        when(calificacionService.registrar(any(CalificacionesRequest.class)))
                .thenThrow(new ConflictoException(
                        "La inscripcion 1 ya tiene una calificacion registrada"));

        // Act + Assert
        mockMvc.perform(post("/api/calificacion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestValido())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(
                        "La inscripcion 1 ya tiene una calificacion registrada"));
    }

    @Test
    void registrar_inscripcionInexistente_lanzaRecursoNoEncontradoException() throws Exception {
        // Arrange
        when(calificacionService.registrar(any(CalificacionesRequest.class)))
                .thenThrow(new RecursoNoEncontradoException("Inscripcion no encontrado con id: 9"));

        // Act + Assert
        mockMvc.perform(post("/api/calificacion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new CalificacionesRequest(9L, new BigDecimal("9.5")))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Inscripcion no encontrado con id: 9"));
    }

    @Test
    void registrar_calificacionNula_retorna400() throws Exception {
        // Act + Assert: null viola @NotNull, @Valid falla antes del service
        mockMvc.perform(post("/api/calificacion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new CalificacionesRequest(1L, null))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores").isArray())
                .andExpect(jsonPath("$.errores[0]").value(
                        "calificacion: La calificacion es requerida"));

        verify(calificacionService, never()).registrar(any());
    }

    // ---------- obtenerPorId() ----------

    @Test
    void obtenerPorId_calificacionExistente_retornaCalificacion() throws Exception {
        // Arrange
        when(calificacionService.obtenerPorId(1L)).thenReturn(responseNueveCinco());

        // Act + Assert
        mockMvc.perform(get("/api/calificacion/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.calificacion").value(9.5));
    }

    @Test
    void obtenerPorId_idInexistente_lanzaRecursoNoEncontradoException() throws Exception {
        // Arrange
        when(calificacionService.obtenerPorId(99L))
                .thenThrow(new RecursoNoEncontradoException("Calificacion no encontrado con id: 99"));

        // Act + Assert
        mockMvc.perform(get("/api/calificacion/{id}", 99L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Calificacion no encontrado con id: 99"));
    }

    // ---------- listar() ----------

    @Test
    void listar_conCalificaciones_retornaLista() throws Exception {
        // Arrange
        when(calificacionService.listar())
                .thenReturn(List.of(responseNueveCinco(), responseNueveCinco()));

        // Act + Assert
        mockMvc.perform(get("/api/calificacion"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void listar_errorDeRepositorio_propagaExcepcion() throws Exception {
        // Arrange
        when(calificacionService.listar()).thenThrow(new RuntimeException("fallo de base de datos"));

        // Act + Assert
        mockMvc.perform(get("/api/calificacion"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.detail").value(
                        "Error interno del servidor. Contacte al administrador."));
    }

    // ---------- actualizar() ----------

    @Test
    void actualizar_valorValido_actualizaCalificacion() throws Exception {
        // Arrange
        when(calificacionService.actualizar(any(CalificacionesRequest.class), anyLong()))
                .thenReturn(responseNueveCinco());

        // Act + Assert
        mockMvc.perform(put("/api/calificacion/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestValido())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.calificacion").value(9.5));
    }

    @Test
    void actualizar_idInexistente_lanzaRecursoNoEncontradoException() throws Exception {
        // Arrange
        when(calificacionService.actualizar(any(CalificacionesRequest.class), anyLong()))
                .thenThrow(new RecursoNoEncontradoException("Calificacion no encontrado con id: 99"));

        // Act + Assert
        mockMvc.perform(put("/api/calificacion/{id}", 99L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestValido())))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Calificacion no encontrado con id: 99"));
    }

    // ---------- eliminar() ----------

    @Test
    void eliminar_calificacionExistente_eliminaCalificacion() throws Exception {
        // Act + Assert
        mockMvc.perform(delete("/api/calificacion/{id}", 1L))
                .andExpect(status().isNoContent());

        verify(calificacionService).eliminar(1L);
    }

    @Test
    void eliminar_idInexistente_lanzaRecursoNoEncontradoException() throws Exception {
        // Arrange
        org.mockito.Mockito.doThrow(new RecursoNoEncontradoException(
                        "Calificacion no encontrado con id: 99"))
                .when(calificacionService).eliminar(anyLong());

        // Act + Assert
        mockMvc.perform(delete("/api/calificacion/{id}", 99L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Calificacion no encontrado con id: 99"));
    }
}
