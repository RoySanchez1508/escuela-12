package com.rodrigo.escuela.controllers;

import com.rodrigo.escuela.dto.datos.DatosAlumno;
import com.rodrigo.escuela.dto.datos.DatosGrupo;
import com.rodrigo.escuela.dto.inscripciones.InscripcionesRequest;
import com.rodrigo.escuela.dto.inscripciones.InscripcionesResponse;
import com.rodrigo.escuela.exceptions.ConflictoException;
import com.rodrigo.escuela.exceptions.EntidadRelacionadaException;
import com.rodrigo.escuela.exceptions.RecursoNoEncontradoException;
import com.rodrigo.escuela.services.inscripciones.InscripcionService;
import org.hamcrest.Matchers;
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

@WebMvcTest(InscripcionController.class)
public class InscripcionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private InscripcionService inscripcionService;

    private InscripcionesResponse responseSinCalificacion() {
        return new InscripcionesResponse(
                1L,
                new DatosAlumno("Carlos Gonzalez Ramirez", "2021392790",
                        "carlos.gonzalez@alumnos.com", "11/01/2026"),
                new DatosGrupo("Historia", "Ossciel Acevedo Herrera", "Aula 101", "2026-01"),
                null,
                "03/12/2026");
    }

    private InscripcionesRequest requestValido() {
        return new InscripcionesRequest(1L, 1L);
    }

    // ---------- registrar() ----------

    @Test
    void registrar_datosValidos_registraInscripcion() throws Exception {
        // Arrange
        when(inscripcionService.registrar(any(InscripcionesRequest.class)))
                .thenReturn(responseSinCalificacion());

        // Act + Assert: el DTO sale con calificacion null
        mockMvc.perform(post("/api/inscripcion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestValido())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.alumno.matricula").value("2021392790"))
                .andExpect(jsonPath("$.grupo.periodo").value("2026-01"))
                .andExpect(jsonPath("$.calificacion").value(Matchers.nullValue()));
    }

    @Test
    void registrar_alumnoYGrupoDuplicados_lanzaConflictoException() throws Exception {
        // Arrange
        when(inscripcionService.registrar(any(InscripcionesRequest.class)))
                .thenThrow(new ConflictoException("El alumno ya esta inscrito en ese grupo"));

        // Act + Assert
        mockMvc.perform(post("/api/inscripcion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestValido())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("El alumno ya esta inscrito en ese grupo"));
    }

    @Test
    void registrar_alumnoInexistente_lanzaRecursoNoEncontradoException() throws Exception {
        // Arrange
        when(inscripcionService.registrar(any(InscripcionesRequest.class)))
                .thenThrow(new RecursoNoEncontradoException("Alumno no encontrado con id: 9"));

        // Act + Assert
        mockMvc.perform(post("/api/inscripcion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new InscripcionesRequest(9L, 1L))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Alumno no encontrado con id: 9"));
    }

    // ---------- obtenerPorId() ----------

    @Test
    void obtenerPorId_inscripcionExistente_retornaInscripcion() throws Exception {
        // Arrange
        when(inscripcionService.obtenerPorId(1L)).thenReturn(responseSinCalificacion());

        // Act + Assert
        mockMvc.perform(get("/api/inscripcion/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.alumno.nombre").value("Carlos Gonzalez Ramirez"));
    }

    @Test
    void obtenerPorId_idInexistente_lanzaRecursoNoEncontradoException() throws Exception {
        // Arrange
        when(inscripcionService.obtenerPorId(99L))
                .thenThrow(new RecursoNoEncontradoException("Inscripcion no encontrado con id: 99"));

        // Act + Assert
        mockMvc.perform(get("/api/inscripcion/{id}", 99L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Inscripcion no encontrado con id: 99"));
    }

    // ---------- listar() ----------

    @Test
    void listar_conInscripciones_retornaLista() throws Exception {
        // Arrange
        when(inscripcionService.listar())
                .thenReturn(List.of(responseSinCalificacion(), responseSinCalificacion()));

        // Act + Assert
        mockMvc.perform(get("/api/inscripcion"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void listar_errorDeRepositorio_propagaExcepcion() throws Exception {
        // Arrange
        when(inscripcionService.listar()).thenThrow(new RuntimeException("fallo de base de datos"));

        // Act + Assert
        mockMvc.perform(get("/api/inscripcion"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.detail").value(
                        "Error interno del servidor. Contacte al administrador."));
    }

    // ---------- actualizar() ----------

    @Test
    void actualizar_otroGrupoValido_actualizaInscripcion() throws Exception {
        // Arrange
        when(inscripcionService.actualizar(any(InscripcionesRequest.class), anyLong()))
                .thenReturn(new InscripcionesResponse(
                        1L,
                        new DatosAlumno("Carlos Gonzalez Ramirez", "2021392790",
                                "carlos.gonzalez@alumnos.com", "11/01/2026"),
                        new DatosGrupo("Historia", "Ossciel Acevedo Herrera", "Aula 101", "2026-02"),
                        null,
                        "03/12/2026"));

        // Act + Assert
        mockMvc.perform(put("/api/inscripcion/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new InscripcionesRequest(1L, 2L))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.grupo.periodo").value("2026-02"));
    }

    @Test
    void actualizar_combinacionYaExistente_lanzaConflictoException() throws Exception {
        // Arrange
        when(inscripcionService.actualizar(any(InscripcionesRequest.class), anyLong()))
                .thenThrow(new ConflictoException("El alumno ya está inscrito en ese grupo"));

        // Act + Assert
        mockMvc.perform(put("/api/inscripcion/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestValido())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("El alumno ya está inscrito en ese grupo"));
    }

    // ---------- eliminar() ----------

    @Test
    void eliminar_sinCalificacion_eliminaInscripcion() throws Exception {
        // Act + Assert
        mockMvc.perform(delete("/api/inscripcion/{id}", 1L))
                .andExpect(status().isNoContent());

        verify(inscripcionService).eliminar(1L);
    }

    @Test
    void eliminar_conCalificacion_lanzaEntidadRelacionadaException() throws Exception {
        // Arrange
        org.mockito.Mockito.doThrow(new EntidadRelacionadaException(
                        "No se puede eliminar: la inscripcion tiene una calificacion registrada"))
                .when(inscripcionService).eliminar(anyLong());

        // Act + Assert
        mockMvc.perform(delete("/api/inscripcion/{id}", 1L))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(
                        "No se puede eliminar: la inscripcion tiene una calificacion registrada"));
    }
}
