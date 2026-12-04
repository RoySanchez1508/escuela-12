package com.rodrigo.escuela.controllers;

import com.rodrigo.escuela.dto.cursos.CursosRequest;
import com.rodrigo.escuela.dto.cursos.CursosResponse;
import com.rodrigo.escuela.exceptions.RecursoNoEncontradoException;
import com.rodrigo.escuela.services.cursos.CursoService;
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

@WebMvcTest(CursoController.class)
public class CursoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private CursoService cursoService;

    @Test
    void registrar_debeRetornar201_cuandoDatosSonValidos() throws Exception {
        // Arrange
        CursosRequest request = new CursosRequest(
                "Historia", "Curso de historia universal", 8);
        CursosResponse response = new CursosResponse(
                1L, "Historia", "Curso de historia universal", 8);

        when(cursoService.registrar(any(CursosRequest.class))).thenReturn(response);

        // Act + Assert
        mockMvc.perform(post("/api/curso")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nombre").value("Historia"));
    }

    @Test
    void registrar_debeRetornar400_cuandoElNombreEsMuyCorto() throws Exception {
        // Arrange: "Ab" viola @Size(min = 3) del CursosRequest
        CursosRequest request = new CursosRequest(
                "Ab", "Curso de historia universal", 8);

        // Act + Assert
        mockMvc.perform(post("/api/curso")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(cursoService, never()).registrar(any());
    }

    @Test
    void registrar_debeRetornar400_cuandoLosCreditosSonCero() throws Exception {
        // Arrange: 0 viola @Min(1) de los creditos
        CursosRequest request = new CursosRequest(
                "Historia", "Curso de historia universal", 0);

        // Act + Assert
        mockMvc.perform(post("/api/curso")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(cursoService, never()).registrar(any());
    }

    @Test
    void obtenerPorId_debeRetornar404_cuandoElCursoNoExiste() throws Exception {
        // Arrange
        when(cursoService.obtenerPorId(99L))
                .thenThrow(new RecursoNoEncontradoException("Curso no encontrado con id: 99"));

        // Act + Assert
        mockMvc.perform(get("/api/curso/{id}", 99L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Curso no encontrado con id: 99"));
    }

    @Test
    void obtenerPorId_debeRetornar400_cuandoElIdEsNegativo() throws Exception {
        // El @Positive del CrudController rechaza esto antes de llegar al service
        mockMvc.perform(get("/api/curso/{id}", -1L))
                .andExpect(status().isBadRequest());

        verify(cursoService, never()).obtenerPorId(any());
    }

    // ---------- listar() ----------

    private CursosResponse responseHistoria() {
        return new CursosResponse(1L, "Historia", "Curso de historia universal", 8);
    }

    @Test
    void listar_debeRetornar200_cuandoExistenCursos() throws Exception {
        // Arrange
        when(cursoService.listar()).thenReturn(List.of(responseHistoria(), responseHistoria()));

        // Act + Assert
        mockMvc.perform(get("/api/curso"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void listar_debeRetornar500_cuandoFallaelRepositorio() throws Exception {
        // Arrange
        when(cursoService.listar()).thenThrow(new RuntimeException("fallo de base de datos"));

        // Act + Assert
        mockMvc.perform(get("/api/curso"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.detail").value(
                        "Error interno del servidor. Contacte al administrador."));
    }

    // ---------- actualizar() ----------

    @Test
    void actualizar_debeRetornar200_cuandoDatosSonValidos() throws Exception {
        // Arrange
        when(cursoService.actualizar(any(CursosRequest.class), anyLong()))
                .thenReturn(responseHistoria());

        // Act + Assert
        mockMvc.perform(put("/api/curso/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CursosRequest(
                                "Historia", "Curso de historia universal", 8))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Historia"));
    }

    @Test
    void actualizar_debeRetornar400_cuandoLosCreditosSonCero() throws Exception {
        // Act + Assert
        mockMvc.perform(put("/api/curso/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CursosRequest(
                                "Historia", "Curso de historia universal", 0))))
                .andExpect(status().isBadRequest());

        verify(cursoService, never()).actualizar(any(), anyLong());
    }

    // ---------- eliminar() ----------

    @Test
    void eliminar_debeRetornar204_cuandoElCursoExiste() throws Exception {
        // Act + Assert
        mockMvc.perform(delete("/api/curso/{id}", 1L))
                .andExpect(status().isNoContent());

        verify(cursoService).eliminar(1L);
    }

    @Test
    void eliminar_debeRetornar404_cuandoElCursoNoExiste() throws Exception {
        // Arrange
        org.mockito.Mockito.doThrow(new RecursoNoEncontradoException(
                        "Curso no encontrado con id: 99"))
                .when(cursoService).eliminar(org.mockito.ArgumentMatchers.anyLong());

        // Act + Assert
        mockMvc.perform(delete("/api/curso/{id}", 99L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Curso no encontrado con id: 99"));
    }
}
