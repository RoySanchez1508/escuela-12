package com.rodrigo.escuela.services.inscripciones;

import com.rodrigo.escuela.dto.inscripciones.InscripcionesRequest;
import com.rodrigo.escuela.dto.inscripciones.InscripcionesResponse;
import com.rodrigo.escuela.entities.Alumno;
import com.rodrigo.escuela.entities.Calificacion;
import com.rodrigo.escuela.entities.Curso;
import com.rodrigo.escuela.entities.Grupo;
import com.rodrigo.escuela.entities.Inscripcion;
import com.rodrigo.escuela.entities.Maestro;
import com.rodrigo.escuela.entities.Aula;
import com.rodrigo.escuela.exceptions.ConflictoException;
import com.rodrigo.escuela.exceptions.EntidadRelacionadaException;
import com.rodrigo.escuela.exceptions.RecursoNoEncontradoException;
import com.rodrigo.escuela.mappers.InscripcionMapper;
import com.rodrigo.escuela.repositories.AlumnoRepository;
import com.rodrigo.escuela.repositories.GrupoRepository;
import com.rodrigo.escuela.repositories.InscripcionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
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
public class InscripcionServiceImplTest {

    @Mock
    private InscripcionRepository inscripcionRepository;

    @Mock
    private AlumnoRepository alumnoRepository;

    @Mock
    private GrupoRepository grupoRepository;

    private InscripcionServiceImpl inscripcionService;

    //constantes
    private Alumno alumno;
    private Grupo grupo;
    private Grupo otroGrupo;
    private Inscripcion inscripcion;
    private InscripcionesRequest request;

    //El mapper es real para que el service ejercite a la entidad Inscripcion (no se mockea)
    @BeforeEach
    void setUp() {
        inscripcionService = new InscripcionServiceImpl(
                inscripcionRepository,
                alumnoRepository,
                grupoRepository,
                new InscripcionMapper(alumnoRepository, grupoRepository));

        Curso curso = Curso.create("Historia", "Curso de historia universal", 8);

        Maestro maestro = Maestro.builder()
                .id(1L)
                .nombre("Ossciel")
                .apellidoPaterno("Acevedo")
                .apellidoMaterno("Herrera")
                .email("ossciel.herrera@gmail.com")
                .telefono("5512345678")
                .build();

        Aula aula = Aula.builder()
                .id(1L)
                .nombre("Aula 101")
                .capacidad(30)
                .build();

        alumno = Alumno.builder()
                .id(1L)
                .nombre("Carlos")
                .apellidoPaterno("Gonzalez")
                .apellidoMaterno("Ramirez")
                .email("carlos.gonzalez@alumnos.com")
                .matricula("2021392790")
                .build();

        grupo = Grupo.builder()
                .id(1L)
                .curso(curso)
                .maestro(maestro)
                .aula(aula)
                .periodo("2026-01")
                .build();

        otroGrupo = Grupo.builder()
                .id(2L)
                .curso(curso)
                .maestro(maestro)
                .aula(aula)
                .periodo("2026-02")
                .build();

        inscripcion = Inscripcion.builder()
                .id(1L)
                .alumno(alumno)
                .grupo(grupo)
                .build();

        request = new InscripcionesRequest(1L, 1L);
    }

    // ---------- registrar() ----------

    @Test
    void registrar_datosValidos_registraInscripcion() {
        // Arrange
        when(inscripcionRepository.existsByAlumnoIdAndGrupoId(1L, 1L)).thenReturn(false);
        when(alumnoRepository.findById(1L)).thenReturn(Optional.of(alumno));
        when(grupoRepository.findById(1L)).thenReturn(Optional.of(grupo));

        // Act
        InscripcionesResponse resultado = inscripcionService.registrar(request);

        // Assert: DTO con calificacion null
        assertThat(resultado.id()).isNull();
        assertThat(resultado.calificacion()).isNull();
        assertThat(resultado.alumno().nombre()).isEqualTo("Carlos Gonzalez Ramirez");
        assertThat(resultado.grupo().periodo()).isEqualTo("2026-01");
        verify(inscripcionRepository).saveAndFlush(any(Inscripcion.class));
    }

    @Test
    void registrar_alumnoYGrupoDuplicados_lanzaConflictoException() {
        // Arrange: la combinacion alumno+grupo ya existe
        when(inscripcionRepository.existsByAlumnoIdAndGrupoId(1L, 1L)).thenReturn(true);

        // Act + Assert
        assertThatThrownBy(() -> inscripcionService.registrar(request))
                .isInstanceOf(ConflictoException.class)
                .hasMessage("El alumno ya esta inscrito en ese grupo");

        verify(inscripcionRepository, never()).saveAndFlush(any(Inscripcion.class));
    }

    @Test
    void registrar_alumnoInexistente_lanzaRecursoNoEncontradoException() {
        // Arrange: combinacion libre pero el alumno no existe
        InscripcionesRequest requestAlumnoFalso = new InscripcionesRequest(9L, 1L);

        when(inscripcionRepository.existsByAlumnoIdAndGrupoId(9L, 1L)).thenReturn(false);
        when(alumnoRepository.findById(9L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> inscripcionService.registrar(requestAlumnoFalso))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessageContaining("Alumno no encontrado con id: 9");

        verify(inscripcionRepository, never()).saveAndFlush(any(Inscripcion.class));
    }

    // ---------- obtenerPorId() ----------

    @Test
    void obtenerPorId_inscripcionExistente_retornaInscripcion() {
        // Arrange
        when(inscripcionRepository.findById(1L)).thenReturn(Optional.of(inscripcion));

        // Act
        InscripcionesResponse resultado = inscripcionService.obtenerPorId(1L);

        // Assert
        assertThat(resultado.id()).isEqualTo(1L);
        assertThat(resultado.calificacion()).isNull();
        assertThat(resultado.fechaInscripcion()).isNotBlank();
    }

    @Test
    void obtenerPorId_idInexistente_lanzaRecursoNoEncontradoException() {
        // Arrange
        when(inscripcionRepository.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> inscripcionService.obtenerPorId(99L))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessageContaining("Inscripcion no encontrado con id: 99");
    }

    // ---------- listar() ----------

    @Test
    void listar_conInscripciones_retornaLista() {
        // Arrange
        when(inscripcionRepository.findAll()).thenReturn(List.of(inscripcion));

        // Act
        List<InscripcionesResponse> resultado = inscripcionService.listar();

        // Assert
        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).alumno().matricula()).isEqualTo("2021392790");
    }

    // ---------- actualizar() ----------

    @Test
    void actualizar_otroGrupoValido_actualizaInscripcion() {
        // Arrange: moviendo la inscripcion al grupo 2, la busqueda usa IdNot
        // por lo que ella misma no se conflicto
        InscripcionesRequest requestOtroGrupo = new InscripcionesRequest(1L, 2L);

        when(inscripcionRepository.findById(1L)).thenReturn(Optional.of(inscripcion));
        when(alumnoRepository.findById(1L)).thenReturn(Optional.of(alumno));
        when(grupoRepository.findById(2L)).thenReturn(Optional.of(otroGrupo));
        when(inscripcionRepository.existsByAlumnoIdAndGrupoIdAndIdNot(1L, 2L, 1L))
                .thenReturn(false);

        // Act
        InscripcionesResponse resultado = inscripcionService.actualizar(requestOtroGrupo, 1L);

        // Assert
        assertThat(inscripcion.getGrupo()).isSameAs(otroGrupo);
        assertThat(resultado.grupo().periodo()).isEqualTo("2026-02");
        verify(inscripcionRepository).saveAndFlush(inscripcion);
    }

    @Test
    void actualizar_combinacionYaExistente_lanzaConflictoException() {
        // Arrange: otro registro (distinto a id) ya tiene alumno+grupo
        when(inscripcionRepository.findById(1L)).thenReturn(Optional.of(inscripcion));
        when(alumnoRepository.findById(anyLong())).thenReturn(Optional.of(alumno));
        when(grupoRepository.findById(anyLong())).thenReturn(Optional.of(grupo));
        when(inscripcionRepository.existsByAlumnoIdAndGrupoIdAndIdNot(1L, 1L, 1L))
                .thenReturn(true);

        // Act + Assert
        assertThatThrownBy(() -> inscripcionService.actualizar(request, 1L))
                .isInstanceOf(ConflictoException.class)
                .hasMessage("El alumno ya está inscrito en ese grupo");

        verify(inscripcionRepository, never()).saveAndFlush(any(Inscripcion.class));
    }

    @Test
    void actualizar_idInexistente_lanzaRecursoNoEncontradoException() {
        // Arrange
        when(inscripcionRepository.findById(anyLong())).thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> inscripcionService.actualizar(request, 99L))
                .isInstanceOf(RecursoNoEncontradoException.class);

        verify(inscripcionRepository, never()).saveAndFlush(any(Inscripcion.class));
    }

    // ---------- eliminar() ----------

    @Test
    void eliminar_sinCalificacion_eliminaInscripcion() {
        // Arrange
        when(inscripcionRepository.findById(1L)).thenReturn(Optional.of(inscripcion));

        // Act
        inscripcionService.eliminar(1L);

        // Assert
        verify(inscripcionRepository).delete(inscripcion);
    }

    @Test
    void eliminar_conCalificacion_lanzaEntidadRelacionadaException() {
        // Arrange: la inscripcion ya tiene calificacion asociada
        inscripcion = Inscripcion.builder()
                .id(1L)
                .alumno(alumno)
                .grupo(grupo)
                .calificacion(Calificacion.builder()
                        .id(1L)
                        .calificacion(new BigDecimal("9.5"))
                        .build())
                .build();

        when(inscripcionRepository.findById(1L)).thenReturn(Optional.of(inscripcion));

        // Act + Assert
        assertThatThrownBy(() -> inscripcionService.eliminar(1L))
                .isInstanceOf(EntidadRelacionadaException.class)
                .hasMessageContaining("tiene una calificacion registrada");

        verify(inscripcionRepository, never()).delete(any(Inscripcion.class));
    }

    @Test
    void eliminar_idInexistente_lanzaRecursoNoEncontradoException() {
        // Arrange
        when(inscripcionRepository.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> inscripcionService.eliminar(99L))
                .isInstanceOf(RecursoNoEncontradoException.class);

        verify(inscripcionRepository, never()).delete(any(Inscripcion.class));
    }
}
