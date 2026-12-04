package com.rodrigo.escuela.controllers;

import com.rodrigo.escuela.dto.datos.DatosGrupo;
import com.rodrigo.escuela.dto.horarios.HorariosRequest;
import com.rodrigo.escuela.dto.horarios.HorariosResponse;
import com.rodrigo.escuela.exceptions.ConflictoException;
import com.rodrigo.escuela.exceptions.DatoInvalidoException;
import com.rodrigo.escuela.exceptions.RecursoNoEncontradoException;
import com.rodrigo.escuela.services.horarios.HorariosService;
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

@WebMvcTest(HorarioController.class)
public class HorarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private HorariosService horariosService;

    private HorariosResponse responseLunes() {
        return new HorariosResponse(
                1L,
                new DatosGrupo("Historia", "Ossciel Acevedo Herrera", "Aula 101", "2026-01"),
                "Lunes 08:00 - 10:00");
    }

    private HorariosRequest requestValido() {
        return new HorariosRequest(1L, "Lunes", "08:00", "10:00");
    }

    // ---------- registrar() ----------

    @Test
    void registrar_datosValidos_registraHorario() throws Exception {
        // Arrange
        when(horariosService.registrar(any(HorariosRequest.class))).thenReturn(responseLunes());

        // Act + Assert
        mockMvc.perform(post("/api/horarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestValido())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.horario").value("Lunes 08:00 - 10:00"))
                .andExpect(jsonPath("$.grupo.periodo").value("2026-01"));
    }

    @Test
    void registrar_mismoGrupoDatosIgualesExceptoPeriodo_registraExitosamente() throws Exception {
        // Arrange: el servicio resuelve el traslape por periodo y registra
        when(horariosService.registrar(any(HorariosRequest.class)))
                .thenReturn(new HorariosResponse(
                        2L,
                        new DatosGrupo("Historia", "Ossciel Acevedo Herrera", "Aula 101", "2026-02"),
                        "Lunes 08:00 - 10:00"));

        // Act + Assert
        mockMvc.perform(post("/api/horarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new HorariosRequest(2L, "Lunes", "08:00", "10:00"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.grupo.periodo").value("2026-02"));
    }

    @Test
    void registrar_horaInicioMayorAHoraFin_lanzaDatoInvalidoException() throws Exception {
        // Arrange: la entidad rechaza 10:00 -> 08:00
        when(horariosService.registrar(any(HorariosRequest.class)))
                .thenThrow(new DatoInvalidoException(
                        "La hora de fin debe ser posterior a la hora de inicio"));

        // Act + Assert
        mockMvc.perform(post("/api/horarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new HorariosRequest(1L, "Lunes", "10:00", "08:00"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(
                        "La hora de fin debe ser posterior a la hora de inicio"));
    }

    @Test
    void registrar_horaInicioIgualAHoraFin_lanzaDatoInvalidoException() throws Exception {
        // Arrange
        when(horariosService.registrar(any(HorariosRequest.class)))
                .thenThrow(new DatoInvalidoException(
                        "La hora de fin debe ser posterior a la hora de inicio"));

        // Act + Assert
        mockMvc.perform(post("/api/horarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new HorariosRequest(1L, "Lunes", "08:00", "08:00"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void registrar_aulaOcupadaPorOtroGrupo_lanzaConflictoException() throws Exception {
        // Arrange
        when(horariosService.registrar(any(HorariosRequest.class)))
                .thenThrow(new ConflictoException(
                        "El aula Aula 101 ya esta ocupada: Lunes 09:00 - 11:00"));

        // Act + Assert
        mockMvc.perform(post("/api/horarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestValido())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(
                        "El aula Aula 101 ya esta ocupada: Lunes 09:00 - 11:00"));
    }

    @Test
    void registrar_traslapeEnElMismoGrupo_lanzaConflictoException() throws Exception {
        // Arrange
        when(horariosService.registrar(any(HorariosRequest.class)))
                .thenThrow(new ConflictoException(
                        "El horario se traslapa con Lunes 08:00 - 10:00 del mismo grupo"));

        // Act + Assert
        mockMvc.perform(post("/api/horarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestValido())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(
                        "El horario se traslapa con Lunes 08:00 - 10:00 del mismo grupo"));
    }

    @Test
    void registrar_formatoHoraInvalido_retorna400() throws Exception {
        // Act + Assert: "8:00" viola @Pattern HH:mm (falta el digito guia)
        mockMvc.perform(post("/api/horarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new HorariosRequest(1L, "Lunes", "8:00", "10:00"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores").isArray())
                .andExpect(jsonPath("$.errores[0]").value(
                        "horaInicio: La hora de inicio debe tener el formato HH:mm"));

        // Act + Assert: "25:00" tampoco es una hora valida
        mockMvc.perform(post("/api/horarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new HorariosRequest(1L, "Lunes", "08:00", "25:00"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores").isArray());

        verify(horariosService, never()).registrar(any());
    }

    @Test
    void registrar_grupoInexistente_lanzaRecursoNoEncontradoException() throws Exception {
        // Arrange
        when(horariosService.registrar(any(HorariosRequest.class)))
                .thenThrow(new RecursoNoEncontradoException("Grupo no encontrado con id: 9"));

        // Act + Assert
        mockMvc.perform(post("/api/horarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new HorariosRequest(9L, "Lunes", "08:00", "10:00"))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Grupo no encontrado con id: 9"));
    }

    // ---------- obtenerPorId() ----------

    @Test
    void obtenerPorId_horarioExistente_retornaHorario() throws Exception {
        // Arrange
        when(horariosService.obtenerPorId(1L)).thenReturn(responseLunes());

        // Act + Assert
        mockMvc.perform(get("/api/horarios/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.horario").value("Lunes 08:00 - 10:00"));
    }

    @Test
    void obtenerPorId_idInexistente_lanzaRecursoNoEncontradoException() throws Exception {
        // Arrange
        when(horariosService.obtenerPorId(99L))
                .thenThrow(new RecursoNoEncontradoException("Horario no encontrado con id: 99"));

        // Act + Assert
        mockMvc.perform(get("/api/horarios/{id}", 99L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Horario no encontrado con id: 99"));
    }

    // ---------- listar() ----------

    @Test
    void listar_conHorarios_retornaLista() throws Exception {
        // Arrange
        when(horariosService.listar()).thenReturn(List.of(responseLunes(), responseLunes()));

        // Act + Assert
        mockMvc.perform(get("/api/horarios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void listar_errorDeRepositorio_propagaExcepcion() throws Exception {
        // Arrange
        when(horariosService.listar()).thenThrow(new RuntimeException("fallo de base de datos"));

        // Act + Assert
        mockMvc.perform(get("/api/horarios"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.detail").value(
                        "Error interno del servidor. Contacte al administrador."));
    }

    // ---------- actualizar() ----------

    @Test
    void actualizar_datosValidos_actualizaHorario() throws Exception {
        // Arrange
        when(horariosService.actualizar(any(HorariosRequest.class), anyLong()))
                .thenReturn(new HorariosResponse(
                        1L,
                        new DatosGrupo("Historia", "Ossciel Acevedo Herrera", "Aula 101", "2026-01"),
                        "Martes 10:00 - 12:00"));

        // Act + Assert
        mockMvc.perform(put("/api/horarios/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new HorariosRequest(1L, "Martes", "10:00", "12:00"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.horario").value("Martes 10:00 - 12:00"));
    }

    @Test
    void actualizar_mismoGrupoDatosIgualesExceptoPeriodo_actualizaExitosamente() throws Exception {
        // Arrange
        when(horariosService.actualizar(any(HorariosRequest.class), anyLong()))
                .thenReturn(new HorariosResponse(
                        1L,
                        new DatosGrupo("Historia", "Ossciel Acevedo Herrera", "Aula 101", "2026-02"),
                        "Lunes 08:00 - 10:00"));

        // Act + Assert
        mockMvc.perform(put("/api/horarios/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new HorariosRequest(2L, "Lunes", "08:00", "10:00"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.grupo.periodo").value("2026-02"));
    }

    @Test
    void actualizar_horaInicioMayorAHoraFin_lanzaDatoInvalidoException() throws Exception {
        // Arrange
        when(horariosService.actualizar(any(HorariosRequest.class), anyLong()))
                .thenThrow(new DatoInvalidoException(
                        "La hora de fin debe ser posterior a la hora de inicio"));

        // Act + Assert
        mockMvc.perform(put("/api/horarios/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new HorariosRequest(1L, "Lunes", "10:00", "08:00"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(
                        "La hora de fin debe ser posterior a la hora de inicio"));
    }

    @Test
    void actualizar_aulaOcupadaPorOtroGrupo_lanzaConflictoException() throws Exception {
        // Arrange
        when(horariosService.actualizar(any(HorariosRequest.class), anyLong()))
                .thenThrow(new ConflictoException(
                        "El aula Aula 101 ya esta ocupada: Lunes 10:00 - 12:00"));

        // Act + Assert
        mockMvc.perform(put("/api/horarios/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new HorariosRequest(1L, "Lunes", "09:00", "11:00"))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(
                        "El aula Aula 101 ya esta ocupada: Lunes 10:00 - 12:00"));
    }

    @Test
    void actualizar_idInexistente_lanzaRecursoNoEncontradoException() throws Exception {
        // Arrange
        when(horariosService.actualizar(any(HorariosRequest.class), anyLong()))
                .thenThrow(new RecursoNoEncontradoException("Horario no encontrado con id: 99"));

        // Act + Assert
        mockMvc.perform(put("/api/horarios/{id}", 99L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestValido())))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Horario no encontrado con id: 99"));
    }

    // ---------- eliminar() ----------

    @Test
    void eliminar_horarioExistente_eliminaHorario() throws Exception {
        // Act + Assert
        mockMvc.perform(delete("/api/horarios/{id}", 1L))
                .andExpect(status().isNoContent());

        verify(horariosService).eliminar(1L);
    }

    @Test
    void eliminar_idInexistente_lanzaRecursoNoEncontradoException() throws Exception {
        // Arrange
        org.mockito.Mockito.doThrow(new RecursoNoEncontradoException(
                        "Horario no encontrado con id: 99"))
                .when(horariosService).eliminar(anyLong());

        // Act + Assert
        mockMvc.perform(delete("/api/horarios/{id}", 99L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Horario no encontrado con id: 99"));
    }
}
