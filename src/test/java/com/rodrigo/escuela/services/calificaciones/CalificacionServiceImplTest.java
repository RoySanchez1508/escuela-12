package com.rodrigo.escuela.services.calificaciones;

import com.rodrigo.escuela.dto.calificaciones.CalificacionesRequest;
import com.rodrigo.escuela.dto.calificaciones.CalificacionesResponse;
import com.rodrigo.escuela.entities.Alumno;
import com.rodrigo.escuela.entities.Aula;
import com.rodrigo.escuela.entities.Calificacion;
import com.rodrigo.escuela.entities.Curso;
import com.rodrigo.escuela.entities.Grupo;
import com.rodrigo.escuela.entities.Inscripcion;
import com.rodrigo.escuela.entities.Maestro;
import com.rodrigo.escuela.exceptions.ConflictoException;
import com.rodrigo.escuela.exceptions.RecursoNoEncontradoException;
import com.rodrigo.escuela.mappers.CalificacionMapper;
import com.rodrigo.escuela.repositories.CalificacionRepository;
import com.rodrigo.escuela.repositories.InscripcionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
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
public class CalificacionServiceImplTest {

    @Mock
    private CalificacionRepository calificacionRepository;

    @Mock
    private InscripcionRepository inscripcionRepository;

    private CalificacionServiceImpl calificacionService;

    //constantes
    private Inscripcion inscripcion;
    private Calificacion calificacion;
    private CalificacionesRequest request;

    //El mapper es real para que el service ejercite a la entidad Calificacion (no se mockea)
    @BeforeEach
    void setUp() {
        calificacionService = new CalificacionServiceImpl(
                calificacionRepository,
                inscripcionRepository,
                new CalificacionMapper(inscripcionRepository));

        inscripcion = Inscripcion.builder()
                .id(1L)
                .alumno(Alumno.builder()
                        .id(1L)
                        .nombre("Carlos")
                        .apellidoPaterno("Gonzalez")
                        .apellidoMaterno("Ramirez")
                        .email("carlos.gonzalez@alumnos.com")
                        .matricula("2021392790")
                        .build())
                .grupo(Grupo.builder()
                        .id(1L)
                        .curso(Curso.create("Historia", "Curso de historia universal", 8))
                        .maestro(Maestro.builder()
                                .id(1L)
                                .nombre("Ossciel")
                                .apellidoPaterno("Acevedo")
                                .apellidoMaterno("Herrera")
                                .email("ossciel.herrera@gmail.com")
                                .telefono("5512345678")
                                .build())
                        .aula(Aula.builder()
                                .id(1L)
                                .nombre("Aula 101")
                                .capacidad(30)
                                .build())
                        .periodo("2026-01")
                        .build())
                .build();

        calificacion = Calificacion.builder()
                .id(1L)
                .inscripcion(inscripcion)
                .calificacion(new BigDecimal("8.0"))
                .fechaRegistro(LocalDate.of(2026, 11, 1))
                .build();

        request = new CalificacionesRequest(1L, new BigDecimal("9.5"));
    }

    // ---------- registrar() ----------

    @Test
    void registrar_datosValidos_registraCalificacion() {
        // Arrange
        when(inscripcionRepository.findById(1L)).thenReturn(Optional.of(inscripcion));
        when(calificacionRepository.existsByInscripcionId(1L)).thenReturn(false);

        // Act
        CalificacionesResponse resultado = calificacionService.registrar(request);

        // Assert: se asocio la calificacion a la inscripcion
        assertThat(resultado.calificacion()).isEqualByComparingTo("9.5");
        assertThat(resultado.inscripcion().alumno().matricula()).isEqualTo("2021392790");
        assertThat(resultado.fechaRegistro()).isNotBlank();
        verify(calificacionRepository).saveAndFlush(any(Calificacion.class));
    }

    @Test
    void registrar_inscripcionYaCalificada_lanzaConflictoException() {
        // Arrange: una calificacion por inscripcion
        when(inscripcionRepository.findById(1L)).thenReturn(Optional.of(inscripcion));
        when(calificacionRepository.existsByInscripcionId(1L)).thenReturn(true);

        // Act + Assert
        assertThatThrownBy(() -> calificacionService.registrar(request))
                .isInstanceOf(ConflictoException.class)
                .hasMessage("La inscripcion 1 ya tiene una calificacion registrada");

        verify(calificacionRepository, never()).saveAndFlush(any(Calificacion.class));
    }

    @Test
    void registrar_inscripcionInexistente_lanzaRecursoNoEncontradoException() {
        // Arrange
        CalificacionesRequest requestInscripcionFalsa =
                new CalificacionesRequest(9L, new BigDecimal("9.5"));

        when(inscripcionRepository.findById(9L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> calificacionService.registrar(requestInscripcionFalsa))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessageContaining("Inscripcion no encontrado con id: 9");

        verify(calificacionRepository, never()).saveAndFlush(any(Calificacion.class));
    }

    // ---------- obtenerPorId() ----------

    @Test
    void obtenerPorId_calificacionExistente_retornaCalificacion() {
        // Arrange
        when(calificacionRepository.findById(1L)).thenReturn(Optional.of(calificacion));

        // Act
        CalificacionesResponse resultado = calificacionService.obtenerPorId(1L);

        // Assert
        assertThat(resultado.id()).isEqualTo(1L);
        assertThat(resultado.calificacion()).isEqualByComparingTo("8.0");
        assertThat(resultado.inscripcion().grupo().periodo()).isEqualTo("2026-01");
    }

    @Test
    void obtenerPorId_idInexistente_lanzaRecursoNoEncontradoException() {
        // Arrange
        when(calificacionRepository.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> calificacionService.obtenerPorId(99L))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessageContaining("Calificacion no encontrado con id: 99");
    }

    // ---------- listar() ----------

    @Test
    void listar_conCalificaciones_retornaLista() {
        // Arrange
        when(calificacionRepository.findAll()).thenReturn(List.of(calificacion));

        // Act
        List<CalificacionesResponse> resultado = calificacionService.listar();

        // Assert
        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).calificacion()).isEqualByComparingTo("8.0");
    }

    // ---------- actualizar() ----------

    @Test
    void actualizar_valorValido_actualizaCalificacion() {
        // Arrange: la misma calificacion apunta a la misma inscripcion,
        // la busqueda con IdNot la excluye y no hay conflicto
        when(calificacionRepository.findById(1L)).thenReturn(Optional.of(calificacion));
        when(inscripcionRepository.findById(1L)).thenReturn(Optional.of(inscripcion));
        when(calificacionRepository.existsByInscripcionIdAndIdNot(1L, 1L)).thenReturn(false);

        // Act
        CalificacionesResponse resultado = calificacionService.actualizar(request, 1L);

        // Assert
        assertThat(resultado.calificacion()).isEqualByComparingTo("9.5");
        assertThat(calificacion.getCalificacion()).isEqualByComparingTo("9.5");

        // Se conserva la fecha de registro original
        assertThat(calificacion.getFechaRegistro()).isEqualTo(LocalDate.of(2026, 11, 1));
    }

    @Test
    void actualizar_idInexistente_lanzaRecursoNoEncontradoException() {
        // Arrange
        when(calificacionRepository.findById(anyLong())).thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> calificacionService.actualizar(request, 99L))
                .isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void actualizar_otraCalificacionOcupaInscripcion_lanzaConflictoException() {
        // Arrange
        when(calificacionRepository.findById(1L)).thenReturn(Optional.of(calificacion));
        when(inscripcionRepository.findById(1L)).thenReturn(Optional.of(inscripcion));
        when(calificacionRepository.existsByInscripcionIdAndIdNot(1L, 1L)).thenReturn(true);

        // Act + Assert
        assertThatThrownBy(() -> calificacionService.actualizar(request, 1L))
                .isInstanceOf(ConflictoException.class)
                .hasMessage("La inscripcion 1 ya tiene otra calificacion registrada");

        assertThat(calificacion.getCalificacion()).isEqualByComparingTo("8.0");
    }

    // ---------- eliminar() ----------

    @Test
    void eliminar_calificacionExistente_eliminaCalificacion() {
        // Arrange
        when(calificacionRepository.findById(1L)).thenReturn(Optional.of(calificacion));

        // Act
        calificacionService.eliminar(1L);

        // Assert
        verify(calificacionRepository).delete(calificacion);
    }

    @Test
    void eliminar_idInexistente_lanzaRecursoNoEncontradoException() {
        // Arrange
        when(calificacionRepository.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> calificacionService.eliminar(99L))
                .isInstanceOf(RecursoNoEncontradoException.class);

        verify(calificacionRepository, never()).delete(any(Calificacion.class));
    }
}
