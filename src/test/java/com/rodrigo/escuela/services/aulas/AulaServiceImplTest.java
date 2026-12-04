package com.rodrigo.escuela.services.aulas;

import com.rodrigo.escuela.dto.aulas.AulasRequest;
import com.rodrigo.escuela.dto.aulas.AulasResponse;
import com.rodrigo.escuela.entities.Aula;
import com.rodrigo.escuela.exceptions.ConflictoException;
import com.rodrigo.escuela.exceptions.EntidadRelacionadaException;
import com.rodrigo.escuela.exceptions.RecursoNoEncontradoException;
import com.rodrigo.escuela.mappers.AulaMapper;
import com.rodrigo.escuela.repositories.AulaRepository;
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
public class AulaServiceImplTest {

    @Mock
    private AulaMapper aulaMapper;

    @Mock
    private GrupoRepository grupoRepository;

    @Mock
    private AulaRepository aulaRepository;

    @InjectMocks
    private AulaServiceImpl aulaService;

    //constantes
    private Aula aula;
    private AulasResponse aulaResponse;
    private AulasRequest request;

    //Cargar valores antes de cada test
    @BeforeEach
    void setUp() {
        aula = Aula.builder()
                .id(1L)
                .nombre("Aula 101")
                .capacidad(30)
                .build();

        aulaResponse = new AulasResponse(1L, "Aula 101", 30);

        request = new AulasRequest("Aula 101", 30);
    }

    // ---------- listar() ----------

    @Test
    void listar_debeRetornarListaDeAulas_cuandoExistenRegistros() {
        // Arrange
        when(aulaRepository.findAll()).thenReturn(List.of(aula));
        when(aulaMapper.entidadAResponse(aula)).thenReturn(aulaResponse);

        // Act
        List<AulasResponse> resultado = aulaService.listar();

        // Assert
        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).nombre()).isEqualTo("Aula 101");

        verify(aulaRepository).findAll();
    }

    // ---------- obtenerPorId() ----------

    @Test
    void obtenerPorId_debeRetornarAula_cuandoExiste() {
        // Arrange
        when(aulaRepository.findById(1L)).thenReturn(Optional.of(aula));
        when(aulaMapper.entidadAResponse(aula)).thenReturn(aulaResponse);

        // Act
        AulasResponse resultado = aulaService.obtenerPorId(1L);

        // Assert
        assertThat(resultado).isEqualTo(aulaResponse);
    }

    @Test
    void obtenerPorId_debeLanzarExcepcion_cuandoNoExiste() {
        // Arrange
        when(aulaRepository.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> aulaService.obtenerPorId(99L))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessageContaining("Aula no encontrado con id: 99");
    }

    // ---------- registrar() ----------

    @Test
    void registrar_debeGuardarAula_cuandoElNombreEsUnico() {
        // Arrange
        when(aulaRepository.existsByNombreIgnoreCase("Aula 101")).thenReturn(false);
        when(aulaMapper.requestAEntidad(request)).thenReturn(aula);
        when(aulaMapper.entidadAResponse(aula)).thenReturn(aulaResponse);

        // Act
        AulasResponse resultado = aulaService.registrar(request);

        // Assert
        assertThat(resultado).isEqualTo(aulaResponse);
        verify(aulaRepository).saveAndFlush(aula);
    }

    @Test
    void registrar_debeLanzarExcepcion_cuandoElNombreYaExiste() {
        // Arrange
        when(aulaRepository.existsByNombreIgnoreCase("Aula 101")).thenReturn(true);

        // Act + Assert
        assertThatThrownBy(() -> aulaService.registrar(request))
                .isInstanceOf(ConflictoException.class)
                .hasMessageContaining("Ya existe una aula con el nombre");

        verify(aulaRepository, never()).saveAndFlush(any(Aula.class));
    }

    // ---------- actualizar() ----------

    @Test
    void actualizar_debeGuardarCambios_cuandoElNombreSigueSiendoUnico() {
        // Arrange
        AulasRequest requestNuevo = new AulasRequest("Aula 202", 45);

        when(aulaRepository.findById(1L)).thenReturn(Optional.of(aula));
        when(aulaRepository.existsByNombreIgnoreCaseAndIdNot("Aula 202", 1L)).thenReturn(false);
        when(aulaMapper.entidadAResponse(aula)).thenReturn(aulaResponse);

        // Act
        AulasResponse resultado = aulaService.actualizar(requestNuevo, 1L);

        // Assert
        assertThat(resultado).isEqualTo(aulaResponse);
        assertThat(aula.getNombre()).isEqualTo("Aula 202");
        assertThat(aula.getCapacidad()).isEqualTo(45);
        verify(aulaRepository).saveAndFlush(aula);
    }

    @Test
    void actualizar_debeLanzarExcepcion_cuandoElNombrePerteneAotraAula() {
        // Arrange
        AulasRequest requestNuevo = new AulasRequest("Aula 303", 20);

        when(aulaRepository.findById(1L)).thenReturn(Optional.of(aula));
        when(aulaRepository.existsByNombreIgnoreCaseAndIdNot("Aula 303", 1L)).thenReturn(true);

        // Act + Assert
        assertThatThrownBy(() -> aulaService.actualizar(requestNuevo, 1L))
                .isInstanceOf(ConflictoException.class)
                .hasMessageContaining("Ya existe una aula con el nombre");

        verify(aulaRepository, never()).saveAndFlush(any(Aula.class));
    }

    @Test
    void actualizar_debeLanzarExcepcion_cuandoNoExiste() {
        // Arrange
        when(aulaRepository.findById(anyLong())).thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> aulaService.actualizar(request, 99L))
                .isInstanceOf(RecursoNoEncontradoException.class);

        verify(aulaRepository, never()).saveAndFlush(any(Aula.class));
    }

    // ---------- eliminar() ----------

    @Test
    void eliminar_debeEliminarAula_cuandoNoTieneGrupos() {
        // Arrange
        when(aulaRepository.findById(1L)).thenReturn(Optional.of(aula));
        when(grupoRepository.existsByAulaId(1L)).thenReturn(false);

        // Act
        aulaService.eliminar(1L);

        // Assert
        verify(aulaRepository).delete(aula);
        verify(aulaRepository).flush();
    }

    @Test
    void eliminar_debeLanzarExcepcion_cuandoTieneGruposAsignados() {
        // Arrange
        when(aulaRepository.findById(1L)).thenReturn(Optional.of(aula));
        when(grupoRepository.existsByAulaId(1L)).thenReturn(true);

        // Act + Assert
        assertThatThrownBy(() -> aulaService.eliminar(1L))
                .isInstanceOf(EntidadRelacionadaException.class)
                .hasMessageContaining("tiene grupos asignados");

        verify(aulaRepository, never()).delete(any(Aula.class));
    }

    @Test
    void eliminar_debeLanzarExcepcion_cuandoNoExiste() {
        // Arrange
        when(aulaRepository.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> aulaService.eliminar(99L))
                .isInstanceOf(RecursoNoEncontradoException.class);

        verify(aulaRepository, never()).delete(any(Aula.class));
    }

    @Test
    void listar_debePropagarExcepcion_cuandoFallaelRepositorio() {
        // Arrange
        when(aulaRepository.findAll()).thenThrow(new RuntimeException("fallo de base de datos"));

        // Act + Assert
        assertThatThrownBy(() -> aulaService.listar())
                .isInstanceOf(RuntimeException.class)
                .hasMessage("fallo de base de datos");
    }
}
