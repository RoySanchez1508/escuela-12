package com.rodrigo.escuela.controllers;

import com.rodrigo.escuela.dto.datos.DatosAula;
import com.rodrigo.escuela.dto.datos.DatosCurso;
import com.rodrigo.escuela.dto.datos.DatosMaestro;
import com.rodrigo.escuela.dto.grupos.GruposRequest;
import com.rodrigo.escuela.dto.grupos.GruposResponse;
import com.rodrigo.escuela.exceptions.ConflictoException;
import com.rodrigo.escuela.exceptions.EntidadRelacionadaException;
import com.rodrigo.escuela.exceptions.RecursoNoEncontradoException;
import com.rodrigo.escuela.services.grupos.GrupoService;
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

@WebMvcTest(GrupoController.class)
public class GrupoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private GrupoService grupoService;

    private GruposResponse responseConHorarios() {
        return new GruposResponse(
                1L,
                new DatosCurso("Historia", "Curso de historia universal", 8),
                new DatosMaestro("Ossciel Acevedo Herrera",
                        "ossciel.herrera@gmail.com", "5512345678"),
                new DatosAula("Aula 101", 30),
                List.of("Lunes 08:00 - 10:00", "Miercoles 08:00 - 10:00"),
                "2026-01");
    }

    private GruposRequest requestValido() {
        return new GruposRequest(1L, 1L, 1L, "2026-01");
    }

    // ---------- registrar() ----------

    @Test
    void registrar_datosValidos_registraGrupo() throws Exception {
        // Arrange: asocia curso, maestro y aula
        when(grupoService.registrar(any(GruposRequest.class))).thenReturn(responseConHorarios());

        // Act + Assert
        mockMvc.perform(post("/api/grupo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestValido())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.curso.nombre").value("Historia"))
                .andExpect(jsonPath("$.maestro.nombre").value("Ossciel Acevedo Herrera"))
                .andExpect(jsonPath("$.aula.nombre").value("Aula 101"))
                .andExpect(jsonPath("$.periodo").value("2026-01"));
    }

    @Test
    void registrar_periodoFormatoValido_registraGrupo() throws Exception {
        // Arrange: @Pattern yyyy-MM acepta 2026-01
        when(grupoService.registrar(any(GruposRequest.class)))
                .thenReturn(new GruposResponse(2L, null, null, null, List.of(), "2026-01"));

        // Act + Assert
        mockMvc.perform(post("/api/grupo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestValido())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.periodo").value("2026-01"));
    }

    @Test
    void registrar_combinacionDuplicada_lanzaConflictoException() throws Exception {
        // Arrange: curso + maestro + aula + periodo ya existe
        when(grupoService.registrar(any(GruposRequest.class)))
                .thenThrow(new ConflictoException("Ya existe un grupo con los registros"));

        // Act + Assert
        mockMvc.perform(post("/api/grupo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestValido())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Ya existe un grupo con los registros"));
    }

    @Test
    void registrar_periodoFormatoInvalido_retorna400() throws Exception {
        // Act + Assert: "2026-1" viola @Pattern, @Valid falla antes del service
        mockMvc.perform(post("/api/grupo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new GruposRequest(1L, 1L, 1L, "2026-1"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores").isArray())
                .andExpect(jsonPath("$.errores[0]").value(
                        "periodo: El periodo debe tener el formato yyyy-MM, por ejemplo 2026-01"));

        // Act + Assert: "2026-13" tampoco es un mes valido
        mockMvc.perform(post("/api/grupo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new GruposRequest(1L, 1L, 1L, "2026-13"))))
                .andExpect(status().isBadRequest());

        verify(grupoService, never()).registrar(any());
    }

    @Test
    void registrar_cursoInexistente_lanzaRecursoNoEncontradoException() throws Exception {
        // Arrange
        when(grupoService.registrar(any(GruposRequest.class)))
                .thenThrow(new RecursoNoEncontradoException("Curso no encontrado con id: 9"));

        // Act + Assert
        mockMvc.perform(post("/api/grupo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new GruposRequest(9L, 1L, 1L, "2026-01"))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Curso no encontrado con id: 9"));
    }

    // ---------- obtenerPorId() ----------

    @Test
    void obtenerPorId_grupoExistente_retornaGrupoConHorarios() throws Exception {
        // Arrange
        when(grupoService.obtenerPorId(1L)).thenReturn(responseConHorarios());

        // Act + Assert
        mockMvc.perform(get("/api/grupo/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.horarios").isArray())
                .andExpect(jsonPath("$.horarios.length()").value(2))
                .andExpect(jsonPath("$.horarios[0]").value("Lunes 08:00 - 10:00"));
    }

    @Test
    void obtenerPorId_idInexistente_lanzaRecursoNoEncontradoException() throws Exception {
        // Arrange
        when(grupoService.obtenerPorId(99L))
                .thenThrow(new RecursoNoEncontradoException("Grupo no encontrado con id: 99"));

        // Act + Assert
        mockMvc.perform(get("/api/grupo/{id}", 99L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Grupo no encontrado con id: 99"));
    }

    // ---------- listar() ----------

    @Test
    void listar_conGrupos_retornaLista() throws Exception {
        // Arrange
        when(grupoService.listar()).thenReturn(List.of(responseConHorarios(), responseConHorarios()));

        // Act + Assert
        mockMvc.perform(get("/api/grupo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void listar_errorDeRepositorio_propagaExcepcion() throws Exception {
        // Arrange: cualquier fallo no previsto del repositorio
        when(grupoService.listar()).thenThrow(new RuntimeException("fallo de base de datos"));

        // Act + Assert: el GlobalExceptionHandler lo convierte en 500
        mockMvc.perform(get("/api/grupo"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.detail").value(
                        "Error interno del servidor. Contacte al administrador."));
    }

    // ---------- actualizar() ----------

    @Test
    void actualizar_datosValidos_actualizaGrupo() throws Exception {
        // Arrange
        when(grupoService.actualizar(any(GruposRequest.class), anyLong()))
                .thenReturn(new GruposResponse(
                        1L, null, null, null, List.of(), "2026-02"));

        // Act + Assert
        mockMvc.perform(put("/api/grupo/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new GruposRequest(2L, 1L, 1L, "2026-02"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.periodo").value("2026-02"));
    }

    @Test
    void actualizar_combinacionDeOtroGrupo_lanzaConflictoException() throws Exception {
        // Arrange
        when(grupoService.actualizar(any(GruposRequest.class), anyLong()))
                .thenThrow(new ConflictoException("Ya existe un grupo con los registros"));

        // Act + Assert
        mockMvc.perform(put("/api/grupo/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestValido())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Ya existe un grupo con los registros"));
    }

    @Test
    void actualizar_periodoFormatoInvalido_retorna400() throws Exception {
        // Act + Assert
        mockMvc.perform(put("/api/grupo/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new GruposRequest(1L, 1L, 1L, "2026-1"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores").isArray());

        verify(grupoService, never()).actualizar(any(), anyLong());
    }

    // ---------- eliminar() ----------

    @Test
    void eliminar_sinInscripcionesNiHorarios_eliminaGrupo() throws Exception {
        // Act + Assert: el service no lanza, el controller responde 204
        mockMvc.perform(delete("/api/grupo/{id}", 1L))
                .andExpect(status().isNoContent());

        verify(grupoService).eliminar(1L);
    }

    @Test
    void eliminar_conInscripciones_lanzaEntidadRelacionadaException() throws Exception {
        // Arrange
        org.mockito.Mockito.doThrow(new EntidadRelacionadaException(
                        "No se puede eliminar el grupo Ya que tiene inscripciones y horarios asignados"))
                .when(grupoService).eliminar(anyLong());

        // Act + Assert
        mockMvc.perform(delete("/api/grupo/{id}", 1L))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(
                        "No se puede eliminar el grupo Ya que tiene inscripciones y horarios asignados"));
    }

    @Test
    void eliminar_conHorarios_lanzaEntidadRelacionadaException() throws Exception {
        // Arrange
        org.mockito.Mockito.doThrow(new EntidadRelacionadaException(
                        "No se puede eliminar el grupo Ya que tiene inscripciones y horarios asignados"))
                .when(grupoService).eliminar(anyLong());

        // Act + Assert
        mockMvc.perform(delete("/api/grupo/{id}", 1L))
                .andExpect(status().isConflict());
    }
}
