package com.rodrigo.escuela.services.maestros;

import com.rodrigo.escuela.dto.maestros.MaestrosRequest;
import com.rodrigo.escuela.dto.maestros.MaestrosResponse;
import com.rodrigo.escuela.entities.Maestro;
import com.rodrigo.escuela.exceptions.ConflictoException;
import com.rodrigo.escuela.exceptions.EntidadRelacionadaException;
import com.rodrigo.escuela.exceptions.RecursoNoEncontradoException;
import com.rodrigo.escuela.mappers.MaestroMapper;
import com.rodrigo.escuela.repositories.GrupoRepository;
import com.rodrigo.escuela.repositories.MaestroRepository;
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
public class MaestroServiceImplTest {

    @Mock
    private MaestroRepository maestroRepository;

    @Mock
    private MaestroMapper maestroMapper;

    @Mock
    private GrupoRepository grupoRepository;

    @InjectMocks
    private MaestroServiceImpl maestroService;

    //constantes
    private Maestro maestro;
    private MaestrosResponse maestroResponse;
    private MaestrosRequest request;

    //Cargar valores antes de cada test
    @BeforeEach
    void setUp() {
        maestro = Maestro.builder()
                .id(1L)
                .nombre("Ossciel")
                .apellidoPaterno("Acevedo")
                .apellidoMaterno("Herrera")
                .email("ossciel.herrera@gmail.com")
                .telefono("5512345678")
                .build();

        maestroResponse = new MaestrosResponse(
                1L, "Ossciel Acevedo Herrera",
                "ossciel.herrera@gmail.com", "5512345678", List.of());

        request = new MaestrosRequest("Ossciel", "Acevedo", "Herrera",
                "ossciel.herrera@gmail.com", "5512345678");
    }

    // ---------- listar() ----------

    @Test
    void listar_debeRetornarListaDeMaestros_cuandoExistenRegistros() {
        // Arrange
        when(maestroRepository.findAll()).thenReturn(List.of(maestro));
        when(maestroMapper.entidadAResponse(maestro)).thenReturn(maestroResponse);

        // Act
        List<MaestrosResponse> resultado = maestroService.listar();

        // Assert
        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).nombre()).isEqualTo("Ossciel Acevedo Herrera");

        verify(maestroRepository).findAll();
    }

    // ---------- obtenerPorId() ----------

    @Test
    void obtenerPorId_debeRetornarMaestro_cuandoExiste() {
        // Arrange
        when(maestroRepository.findById(1L)).thenReturn(Optional.of(maestro));
        when(maestroMapper.entidadAResponse(maestro)).thenReturn(maestroResponse);

        // Act
        MaestrosResponse resultado = maestroService.obtenerPorId(1L);

        // Assert
        assertThat(resultado).isEqualTo(maestroResponse);
    }

    @Test
    void obtenerPorId_debeLanzarExcepcion_cuandoNoExiste() {
        // Arrange
        when(maestroRepository.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> maestroService.obtenerPorId(99L))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessageContaining("Maestro no encontrado con id: 99");
    }

    // ---------- registrar() ----------

    @Test
    void registrar_debeGuardarMaestro_cuandoDatosSonUnicos() {
        // Arrange
        when(maestroRepository.existsByEmailIgnoreCase("ossciel.herrera@gmail.com")).thenReturn(false);
        when(maestroRepository.existsByTelefono("5512345678")).thenReturn(false);
        when(maestroMapper.requestAEntidad(request)).thenReturn(maestro);
        when(maestroMapper.entidadAResponse(maestro)).thenReturn(maestroResponse);

        // Act
        MaestrosResponse resultado = maestroService.registrar(request);

        // Assert
        assertThat(resultado).isEqualTo(maestroResponse);
        verify(maestroRepository).saveAndFlush(maestro);
    }

    @Test
    void registrar_debeLanzarExcepcion_cuandoElEmailYaExiste() {
        // Arrange
        when(maestroRepository.existsByEmailIgnoreCase("ossciel.herrera@gmail.com")).thenReturn(true);

        // Act + Assert
        assertThatThrownBy(() -> maestroService.registrar(request))
                .isInstanceOf(ConflictoException.class)
                .hasMessageContaining("Ya existe un maestro con el email");

        verify(maestroRepository, never()).saveAndFlush(any(Maestro.class));
    }

    @Test
    void registrar_debeLanzarExcepcion_cuandoElTelefonoYaExiste() {
        // Arrange
        when(maestroRepository.existsByEmailIgnoreCase("ossciel.herrera@gmail.com")).thenReturn(false);
        when(maestroRepository.existsByTelefono("5512345678")).thenReturn(true);

        // Act + Assert
        assertThatThrownBy(() -> maestroService.registrar(request))
                .isInstanceOf(ConflictoException.class)
                .hasMessageContaining("Ya existe un maestro con el telefono");

        verify(maestroRepository, never()).saveAndFlush(any(Maestro.class));
    }

    // ---------- actualizar() ----------

    @Test
    void actualizar_debeGuardarCambios_cuandoDatosSiguenSiendoUnicos() {
        // Arrange: request con datos nuevos
        MaestrosRequest requestNuevo = new MaestrosRequest("Ossciel", "Acevedo", "Herrera",
                "ossciel.acevedo@escuela.com", "8199998888");

        when(maestroRepository.findById(1L)).thenReturn(Optional.of(maestro));
        when(maestroRepository.existsByEmailIgnoreCaseAndIdNot("ossciel.acevedo@escuela.com", 1L))
                .thenReturn(false);
        when(maestroRepository.existsByTelefonoIgnoreCaseAndIdNot("8199998888", 1L))
                .thenReturn(false);
        when(maestroMapper.entidadAResponse(maestro)).thenReturn(maestroResponse);

        // Act
        MaestrosResponse resultado = maestroService.actualizar(requestNuevo, 1L);

        // Assert
        assertThat(resultado).isEqualTo(maestroResponse);
        assertThat(maestro.getEmail()).isEqualTo("ossciel.acevedo@escuela.com");
        assertThat(maestro.getTelefono()).isEqualTo("8199998888");
        verify(maestroRepository).saveAndFlush(maestro);
    }

    @Test
    void actualizar_debeLanzarExcepcion_cuandoElEmailPerteneceAotroMaestro() {
        // Arrange
        MaestrosRequest requestNuevo = new MaestrosRequest("Ossciel", "Acevedo", "Herrera",
                "otro.maestro@escuela.com", "5512345678");

        when(maestroRepository.findById(1L)).thenReturn(Optional.of(maestro));
        when(maestroRepository.existsByEmailIgnoreCaseAndIdNot("otro.maestro@escuela.com", 1L))
                .thenReturn(true);

        // Act + Assert
        assertThatThrownBy(() -> maestroService.actualizar(requestNuevo, 1L))
                .isInstanceOf(ConflictoException.class)
                .hasMessageContaining("Ya existe un maestro con el email");

        verify(maestroRepository, never()).saveAndFlush(any(Maestro.class));
    }

    @Test
    void actualizar_debeLanzarExcepcion_cuandoNoExiste() {
        // Arrange
        when(maestroRepository.findById(anyLong())).thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> maestroService.actualizar(request, 99L))
                .isInstanceOf(RecursoNoEncontradoException.class);

        verify(maestroRepository, never()).saveAndFlush(any(Maestro.class));
    }

    // ---------- eliminar() ----------

    @Test
    void eliminar_debeEliminarMaestro_cuandoNoTieneGrupos() {
        // Arrange
        when(maestroRepository.findById(1L)).thenReturn(Optional.of(maestro));
        when(grupoRepository.existsByMaestroId(1L)).thenReturn(false);

        // Act
        maestroService.eliminar(1L);

        // Assert
        verify(maestroRepository).delete(maestro);
        verify(maestroRepository).flush();
    }

    @Test
    void eliminar_debeLanzarExcepcion_cuandoTieneGruposAsignados() {
        // Arrange
        when(maestroRepository.findById(1L)).thenReturn(Optional.of(maestro));
        when(grupoRepository.existsByMaestroId(1L)).thenReturn(true);

        // Act + Assert
        assertThatThrownBy(() -> maestroService.eliminar(1L))
                .isInstanceOf(EntidadRelacionadaException.class)
                .hasMessageContaining("tiene grupos asignados");

        verify(maestroRepository, never()).delete(any(Maestro.class));
    }

    @Test
    void eliminar_debeLanzarExcepcion_cuandoNoExiste() {
        // Arrange
        when(maestroRepository.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> maestroService.eliminar(99L))
                .isInstanceOf(RecursoNoEncontradoException.class);

        verify(maestroRepository, never()).delete(any(Maestro.class));
    }

    @Test
    void listar_debePropagarExcepcion_cuandoFallaelRepositorio() {
        // Arrange
        when(maestroRepository.findAll()).thenThrow(new RuntimeException("fallo de base de datos"));

        // Act + Assert
        assertThatThrownBy(() -> maestroService.listar())
                .isInstanceOf(RuntimeException.class)
                .hasMessage("fallo de base de datos");
    }
}
