package com.rodrigo.escuela.services.alumnos;

import com.rodrigo.escuela.dto.alumnos.AlumnosRequest;
import com.rodrigo.escuela.dto.alumnos.AlumnosResponse;
import com.rodrigo.escuela.entities.Alumno;
import com.rodrigo.escuela.exceptions.DatoInvalidoException;
import com.rodrigo.escuela.exceptions.EntidadRelacionadaException;
import com.rodrigo.escuela.exceptions.RecursoNoEncontradoException;
import com.rodrigo.escuela.mappers.AlumnoMapper;
import com.rodrigo.escuela.repositories.AlumnoRepository;
import com.rodrigo.escuela.repositories.InscripcionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AlumnosServiceImplTest {

    @Mock
    private AlumnoRepository alumnoRepository;

    @Mock
    private InscripcionRepository inscripcionRepository;

    @Mock
    private AlumnoMapper alumnoMapper;

    @InjectMocks
    private AlumnosServiceImpl alumnoService;

    //constantes
    private Alumno alumno;
    private AlumnosResponse alumnoResponse;
    private AlumnosRequest request;

    //Cargar valores antes de cada test
    @BeforeEach
    void setUp() {
        alumno = Alumno.builder()
                .id(1L)
                .nombre("Carlos")
                .apellidoPaterno("Gonzalez")
                .apellidoMaterno("Ramirez")
                .email("carlos.gonzalez@alumnos.com")
                .matricula("2021392790")
                .build();

        alumnoResponse = new AlumnosResponse(
                1L, "Carlos Gonzalez Ramirez",
                "carlos.gonzalez@alumnos.com", "2021392790",
                "03/12/2026", List.of(), new BigDecimal("8.50"));

        request = new AlumnosRequest("Carlos", "Gonzalez", "Ramirez");
    }

    // ---------- listar() ----------

    @Test
    void listar_debeRetornarListaDeAlumnos_cuandoExistenRegistros() {
        // Arrange
        when(alumnoRepository.findAll()).thenReturn(List.of(alumno));
        when(alumnoMapper.entidadAResponse(alumno)).thenReturn(alumnoResponse);

        // Act
        List<AlumnosResponse> resultado = alumnoService.listar();

        // Assert
        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).nombre()).isEqualTo("Carlos Gonzalez Ramirez");

        verify(alumnoRepository).findAll();
    }

    // ---------- obtenerPorId() ----------

    @Test
    void obtenerPorId_debeRetornarAlumno_cuandoExiste() {
        // Arrange
        when(alumnoRepository.findById(1L)).thenReturn(Optional.of(alumno));
        when(alumnoMapper.entidadAResponse(alumno)).thenReturn(alumnoResponse);

        // Act
        AlumnosResponse resultado = alumnoService.obtenerPorId(1L);

        // Assert
        assertThat(resultado).isEqualTo(alumnoResponse);
    }

    @Test
    void obtenerPorId_debeLanzarExcepcion_cuandoNoExiste() {
        // Arrange
        when(alumnoRepository.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> alumnoService.obtenerPorId(99L))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessageContaining("Alumno no encontrado con id: 99");
    }

    // ---------- registrar() ----------

    @Test
    void registrar_debeGuardarAlumno_cuandoDatosSonValidos() {
        // Arrange: email y matricula los genera la base de datos
        when(alumnoRepository.generarEmail("Carlos", "Gonzalez", "Ramirez"))
                .thenReturn("carlos.gonzalez@alumnos.com");
        when(alumnoRepository.generarMatricula("Carlos", "Gonzalez", "Ramirez"))
                .thenReturn("2021392790");

        when(alumnoMapper.requestAEntidad(request,
                "carlos.gonzalez@alumnos.com", "2021392790")).thenReturn(alumno);
        when(alumnoMapper.entidadAResponse(alumno)).thenReturn(alumnoResponse);

        // Act
        AlumnosResponse resultado = alumnoService.registrar(request);

        // Assert
        assertThat(resultado).isEqualTo(alumnoResponse);
        verify(alumnoRepository).saveAndFlush(alumno);
    }

    // ---------- actualizar() ----------

    @Test
    void actualizar_debeGuardarCambios_cuandoHayCambioEnDatos() {
        // Arrange: apellido distinto -> cambioEnDatos retorna true
        AlumnosRequest requestDistinto = new AlumnosRequest("Carlos", "Perez", "Ramirez");

        when(alumnoRepository.findById(1L)).thenReturn(Optional.of(alumno));
        when(alumnoRepository.generarEmail("Carlos", "Perez", "Ramirez"))
                .thenReturn("carlos.perez@alumnos.com");
        when(alumnoRepository.generarMatricula("Carlos", "Perez", "Ramirez"))
                .thenReturn("1234567890");
        when(alumnoMapper.entidadAResponse(alumno)).thenReturn(alumnoResponse);

        // Act
        AlumnosResponse resultado = alumnoService.actualizar(requestDistinto, 1L);

        // Assert
        assertThat(resultado).isEqualTo(alumnoResponse);
        assertThat(alumno.getApellidoPaterno()).isEqualTo("Perez");
        verify(alumnoRepository).saveAndFlush(alumno);
    }

    @Test
    void actualizar_noDebeGuardar_cuandoSonLosMismosDatos() {
        // Arrange: request identico a la entidad -> cambioEnDatos retorna false
        when(alumnoRepository.findById(1L)).thenReturn(Optional.of(alumno));
        when(alumnoMapper.entidadAResponse(alumno)).thenReturn(alumnoResponse);

        // Act
        AlumnosResponse resultado = alumnoService.actualizar(request, 1L);

        // Assert
        assertThat(resultado).isEqualTo(alumnoResponse);
        verify(alumnoRepository, never()).saveAndFlush(any(Alumno.class));
    }

    @Test
    void actualizar_debeLanzarExcepcion_cuandoNoExiste() {
        // Arrange
        when(alumnoRepository.findById(anyLong())).thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> alumnoService.actualizar(request, 99L))
                .isInstanceOf(RecursoNoEncontradoException.class);

        verify(alumnoRepository, never()).saveAndFlush(any(Alumno.class));
    }

    // ---------- eliminar() ----------

    @Test
    void eliminar_debeEliminarAlumno_cuandoNoTieneInscripciones() {
        // Arrange
        when(alumnoRepository.findById(1L)).thenReturn(Optional.of(alumno));
        when(inscripcionRepository.existsByAlumnoId(1L)).thenReturn(false);

        // Act
        alumnoService.eliminar(1L);

        // Assert
        verify(alumnoRepository).delete(alumno);
        verify(alumnoRepository).flush();
    }

    @Test
    void eliminar_debeLanzarExcepcion_cuandoTieneInscripciones() {
        // Arrange
        when(alumnoRepository.findById(1L)).thenReturn(Optional.of(alumno));
        when(inscripcionRepository.existsByAlumnoId(1L)).thenReturn(true);

        // Act + Assert
        assertThatThrownBy(() -> alumnoService.eliminar(1L))
                .isInstanceOf(EntidadRelacionadaException.class)
                .hasMessageContaining("tiene inscripciones asignadas");

        verify(alumnoRepository, never()).delete(any(Alumno.class));
    }

    @Test
    void eliminar_debeLanzarExcepcion_cuandoNoExiste() {
        // Arrange
        when(alumnoRepository.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> alumnoService.eliminar(99L))
                .isInstanceOf(RecursoNoEncontradoException.class);

        verify(alumnoRepository, never()).delete(any(Alumno.class));
    }

    @Test
    void listar_debePropagarExcepcion_cuandoFallaelRepositorio() {
        // Arrange
        when(alumnoRepository.findAll()).thenThrow(new RuntimeException("fallo de base de datos"));

        // Act + Assert
        assertThatThrownBy(() -> alumnoService.listar())
                .isInstanceOf(RuntimeException.class)
                .hasMessage("fallo de base de datos");
    }

    @Test
    void registrar_debePropagarExcepcion_cuandoLaEntidadRechazaLosDatos() {
        // Arrange: la BD genera los datos pero la entidad los rechaza
        when(alumnoRepository.generarEmail("Carlos", "Gonzalez", "Ramirez"))
                .thenReturn("x");
        when(alumnoRepository.generarMatricula("Carlos", "Gonzalez", "Ramirez"))
                .thenReturn("123");
        when(alumnoMapper.requestAEntidad(request, "x", "123"))
                .thenThrow(new DatoInvalidoException(
                        "La matrícula es requerida y debe tener exactamente 10 caracteres"));

        // Act + Assert
        assertThatThrownBy(() -> alumnoService.registrar(request))
                .isInstanceOf(DatoInvalidoException.class);

        verify(alumnoRepository, never()).saveAndFlush(any(Alumno.class));
    }
}
