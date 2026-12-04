package com.rodrigo.escuela.services.cursos;

import com.rodrigo.escuela.dto.cursos.CursosRequest;
import com.rodrigo.escuela.dto.cursos.CursosResponse;
import com.rodrigo.escuela.entities.Curso;
import com.rodrigo.escuela.exceptions.ConflictoException;
import com.rodrigo.escuela.exceptions.EntidadRelacionadaException;
import com.rodrigo.escuela.exceptions.RecursoNoEncontradoException;
import com.rodrigo.escuela.mappers.CursoMapper;
import com.rodrigo.escuela.repositories.CursoRepository;
import com.rodrigo.escuela.repositories.GrupoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class CursoServiceImplTest {

    @Mock
    private CursoRepository cursoRepository;

    @Mock
    private GrupoRepository grupoRepository;

    @Mock
    private CursoMapper cursoMapper;

    @InjectMocks
    private CursoServiceImpl cursoService;

    //constantes
    private Curso curso;
    private CursosResponse cursoResponse;
    private CursosRequest request;

    //Cargar valores antes de cada test
    @BeforeEach
    void setUp() {
        curso = Curso.create("Historia", "Curso de historia universal", 8);

        cursoResponse = new CursosResponse(
                1L, "Historia", "Curso de historia universal", 8);

        request = new CursosRequest("Historia", "Curso de historia universal", 8);
    }

    // ---------- listar() ----------

    @Test
    void listar_debeRetornarListaDeCursos_cuandoExistenRegistros() {
        // Arrange
        when(cursoRepository.findAll()).thenReturn(List.of(curso));
        when(cursoMapper.entidadAResponse(curso)).thenReturn(cursoResponse);

        // Act
        List<CursosResponse> resultado = cursoService.listar();

        // Assert
        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).nombre()).isEqualTo("Historia");

        verify(cursoRepository).findAll();
    }

    // ---------- obtenerPorId() ----------

    @Test
    void obtenerPorId_debeRetornarCurso_cuandoExiste() {
        // Arrange
        when(cursoRepository.findById(1L)).thenReturn(Optional.of(curso));
        when(cursoMapper.entidadAResponse(curso)).thenReturn(cursoResponse);

        // Act
        CursosResponse resultado = cursoService.obtenerPorId(1L);

        // Assert
        assertThat(resultado).isEqualTo(cursoResponse);
    }

    @Test
    void obtenerPorId_debeLanzarExcepcion_cuandoNoExiste() {
        // Arrange
        when(cursoRepository.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> cursoService.obtenerPorId(99L))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessageContaining("Curso no encontrado con id: 99");
    }

    // ---------- registrar() ----------

    @Test
    void registrar_debeGuardarCurso_cuandoElNombreEsUnico() {
        // Arrange
        when(cursoRepository.existsByNombreIgnoreCase("Historia")).thenReturn(false);
        when(cursoMapper.requestAEntidad(request)).thenReturn(curso);
        when(cursoMapper.entidadAResponse(curso)).thenReturn(cursoResponse);

        // Act
        CursosResponse resultado = cursoService.registrar(request);

        // Assert
        assertThat(resultado).isEqualTo(cursoResponse);
        verify(cursoRepository).saveAndFlush(curso);
    }

    @Test
    void registrar_debeLanzarExcepcion_cuandoElNombreYaExiste() {
        // Arrange
        when(cursoRepository.existsByNombreIgnoreCase("Historia")).thenReturn(true);

        // Act + Assert
        assertThatThrownBy(() -> cursoService.registrar(request))
                .isInstanceOf(ConflictoException.class)
                .hasMessageContaining("Ya existe un curso con el nombre");

        verify(cursoRepository, never()).saveAndFlush(any(Curso.class));
    }

    // ---------- actualizar() ----------

    @Test
    void actualizar_debeGuardarCambios_cuandoElNombreSigueSiendoUnico() {
        // Arrange
        CursosRequest requestNuevo = new CursosRequest("Geografia", "Curso de geografia", 10);

        when(cursoRepository.findById(1L)).thenReturn(Optional.of(curso));
        when(cursoRepository.existsByNombreIgnoreCaseAndIdNot("Geografia", 1L)).thenReturn(false);
        when(cursoMapper.entidadAResponse(curso)).thenReturn(cursoResponse);

        // Act
        CursosResponse resultado = cursoService.actualizar(requestNuevo, 1L);

        // Assert
        assertThat(resultado).isEqualTo(cursoResponse);
        assertThat(curso.getNombre()).isEqualTo("Geografia");
        assertThat(curso.getCreditos()).isEqualTo(10);
        verify(cursoRepository).saveAndFlush(curso);
    }

    @Test
    void actualizar_debeLanzarExcepcion_cuandoElNombrePerteneceAotroCurso() {
        // Arrange
        CursosRequest requestNuevo = new CursosRequest("Matematicas", "Curso de matematicas", 6);

        when(cursoRepository.findById(1L)).thenReturn(Optional.of(curso));
        when(cursoRepository.existsByNombreIgnoreCaseAndIdNot("Matematicas", 1L)).thenReturn(true);

        // Act + Assert
        assertThatThrownBy(() -> cursoService.actualizar(requestNuevo, 1L))
                .isInstanceOf(ConflictoException.class)
                .hasMessageContaining("Ya existe un curso con el nombre");

        verify(cursoRepository, never()).saveAndFlush(any(Curso.class));
    }

    @Test
    void actualizar_debeLanzarExcepcion_cuandoNoExiste() {
        // Arrange
        when(cursoRepository.findById(anyLong())).thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> cursoService.actualizar(request, 99L))
                .isInstanceOf(RecursoNoEncontradoException.class);

        verify(cursoRepository, never()).saveAndFlush(any(Curso.class));
    }

    // ---------- eliminar() ----------

    @Test
    void eliminar_debeEliminarCurso_cuandoNoTieneGrupos() {
        // Arrange
        when(cursoRepository.findById(1L)).thenReturn(Optional.of(curso));
        when(grupoRepository.existsByCursoId(1L)).thenReturn(false);

        // Act
        cursoService.eliminar(1L);

        // Assert
        verify(cursoRepository).delete(curso);
        verify(cursoRepository).flush();
    }

    @Test
    void eliminar_debeLanzarExcepcion_cuandoTieneGruposAsignados() {
        // Arrange
        when(cursoRepository.findById(1L)).thenReturn(Optional.of(curso));
        when(grupoRepository.existsByCursoId(1L)).thenReturn(true);

        // Act + Assert
        assertThatThrownBy(() -> cursoService.eliminar(1L))
                .isInstanceOf(EntidadRelacionadaException.class)
                .hasMessageContaining("tiene grupos asignados");

        verify(cursoRepository, never()).delete(any(Curso.class));
    }

    @Test
    void eliminar_debeLanzarExcepcion_cuandoNoExiste() {
        // Arrange
        when(cursoRepository.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> cursoService.eliminar(99L))
                .isInstanceOf(RecursoNoEncontradoException.class);

        verify(cursoRepository, never()).delete(any(Curso.class));
    }

    @Test
    void listar_debePropagarExcepcion_cuandoFallaelRepositorio() {
        // Arrange
        when(cursoRepository.findAll()).thenThrow(new RuntimeException("fallo de base de datos"));

        // Act + Assert
        assertThatThrownBy(() -> cursoService.listar())
                .isInstanceOf(RuntimeException.class)
                .hasMessage("fallo de base de datos");
    }
}
