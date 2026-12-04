package com.rodrigo.escuela.services.horarios;

import com.rodrigo.escuela.dto.horarios.HorariosRequest;
import com.rodrigo.escuela.dto.horarios.HorariosResponse;
import com.rodrigo.escuela.entities.Aula;
import com.rodrigo.escuela.entities.Curso;
import com.rodrigo.escuela.entities.Grupo;
import com.rodrigo.escuela.entities.Horario;
import com.rodrigo.escuela.entities.Maestro;
import com.rodrigo.escuela.enums.DiaSemana;
import com.rodrigo.escuela.exceptions.ConflictoException;
import com.rodrigo.escuela.exceptions.DatoInvalidoException;
import com.rodrigo.escuela.exceptions.RecursoNoEncontradoException;
import com.rodrigo.escuela.mappers.HorarioMapper;
import com.rodrigo.escuela.repositories.GrupoRepository;
import com.rodrigo.escuela.repositories.HorarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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
public class HorariosServiceImplTest {

    @Mock
    private HorarioRepository horarioRepository;

    @Mock
    private GrupoRepository grupoRepository;

    private HorariosServiceImpl horariosService;

    //constantes
    private Grupo grupo;
    private Grupo grupoOtroPeriodo;
    private Grupo grupoDeOtro;
    private Horario horario;
    private HorariosRequest request;

    //El mapper es real para que el service ejercite a la entidad Horario (no se mockea)
    @BeforeEach
    void setUp() {
        horariosService = new HorariosServiceImpl(
                horarioRepository,
                grupoRepository,
                new HorarioMapper(grupoRepository));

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

        grupo = Grupo.builder()
                .id(1L)
                .curso(curso)
                .maestro(maestro)
                .aula(aula)
                .periodo("2026-01")
                .build();

        grupoOtroPeriodo = Grupo.builder()
                .id(2L)
                .curso(curso)
                .maestro(maestro)
                .aula(aula)
                .periodo("2026-02")
                .build();

        grupoDeOtro = Grupo.builder()
                .id(9L)
                .curso(curso)
                .maestro(maestro)
                .aula(aula)
                .periodo("2026-01")
                .build();

        horario = Horario.builder()
                .id(1L)
                .grupo(grupo)
                .diaSemana(DiaSemana.LUNES)
                .horaInicio("08:00")
                .horaFin("10:00")
                .build();

        request = new HorariosRequest(1L, "Lunes", "08:00", "10:00");
    }

    // ---------- registrar() ----------

    @Test
    void registrar_datosValidos_registraHorario() {
        // Arrange
        when(grupoRepository.findById(1L)).thenReturn(Optional.of(grupo));
        when(horarioRepository.findByGrupoId(1L)).thenReturn(List.of());
        when(horarioRepository.findByGrupoAulaIdAndGrupoPeriodo(1L, "2026-01"))
                .thenReturn(List.of());

        // Act
        HorariosResponse resultado = horariosService.registrar(request);

        // Assert
        assertThat(resultado.id()).isNull();
        assertThat(resultado.horario()).isEqualTo("Lunes 08:00 - 10:00");
        assertThat(resultado.grupo().periodo()).isEqualTo("2026-01");
        verify(horarioRepository).saveAndFlush(any(Horario.class));
    }

    @Test
    void registrar_mismoGrupoDatosIgualesExceptoPeriodo_registraExitosamente() {
        // Arrange: se registra el mismo horario (dia y horas) pero en el grupo del
        // periodo 2026-02; las consultas de traslape de ese grupo/aula salen vacias
        HorariosRequest requestOtroPeriodo = new HorariosRequest(2L, "Lunes", "08:00", "10:00");

        when(grupoRepository.findById(2L)).thenReturn(Optional.of(grupoOtroPeriodo));
        when(horarioRepository.findByGrupoId(2L)).thenReturn(List.of());

        // La consulta por aula solo trae horarios del MISMO periodo -> ninguno
        when(horarioRepository.findByGrupoAulaIdAndGrupoPeriodo(1L, "2026-02"))
                .thenReturn(List.of());

        // Act
        HorariosResponse resultado = horariosService.registrar(requestOtroPeriodo);

        // Assert
        assertThat(resultado.horario()).isEqualTo("Lunes 08:00 - 10:00");
        verify(horarioRepository).saveAndFlush(any(Horario.class));
    }

    @Test
    void registrar_horaInicioMayorAHoraFin_lanzaDatoInvalidoException() {
        // Arrange: request con 10:00 - 08:00, el grupo existe
        HorariosRequest requestInvertido = new HorariosRequest(1L, "Lunes", "10:00", "08:00");
        when(grupoRepository.findById(1L)).thenReturn(Optional.of(grupo));

        // Act + Assert
        assertThatThrownBy(() -> horariosService.registrar(requestInvertido))
                .isInstanceOf(DatoInvalidoException.class)
                .hasMessage("La hora de fin debe ser posterior a la hora de inicio");

        verify(horarioRepository, never()).saveAndFlush(any(Horario.class));
    }

    @Test
    void registrar_horaInicioIgualAHoraFin_lanzaDatoInvalidoException() {
        // Arrange: 08:00 - 08:00 no es un rango valido
        HorariosRequest requestIgual = new HorariosRequest(1L, "Lunes", "08:00", "08:00");
        when(grupoRepository.findById(1L)).thenReturn(Optional.of(grupo));

        // Act + Assert
        assertThatThrownBy(() -> horariosService.registrar(requestIgual))
                .isInstanceOf(DatoInvalidoException.class)
                .hasMessage("La hora de fin debe ser posterior a la hora de inicio");

        verify(horarioRepository, never()).saveAndFlush(any(Horario.class));
    }

    @Test
    void registrar_aulaOcupadaPorOtroGrupo_lanzaConflictoException() {
        // Arrange: mismo dia y horas pero en OTRO grupo del mismo aula y periodo
        when(grupoRepository.findById(1L)).thenReturn(Optional.of(grupo));
        when(horarioRepository.findByGrupoId(1L)).thenReturn(List.of());

        Horario ocupandoAula = Horario.builder()
                .id(7L)
                .grupo(grupoDeOtro)
                .diaSemana(DiaSemana.LUNES)
                .horaInicio("09:00")
                .horaFin("11:00")
                .build();

        when(horarioRepository.findByGrupoAulaIdAndGrupoPeriodo(1L, "2026-01"))
                .thenReturn(List.of(ocupandoAula));

        // Act + Assert
        assertThatThrownBy(() -> horariosService.registrar(request))
                .isInstanceOf(ConflictoException.class)
                .hasMessage("El aula Aula 101 ya esta ocupada: Lunes 09:00 - 11:00");

        verify(horarioRepository, never()).saveAndFlush(any(Horario.class));
    }

    @Test
    void registrar_traslapeEnElMismoGrupo_lanzaConflictoException() {
        // Arrange: el propio grupo ya tiene ese horario
        when(grupoRepository.findById(1L)).thenReturn(Optional.of(grupo));
        when(horarioRepository.findByGrupoId(1L)).thenReturn(List.of(horario));

        // Act + Assert
        assertThatThrownBy(() -> horariosService.registrar(request))
                .isInstanceOf(ConflictoException.class)
                .hasMessage("El horario se traslapa con Lunes 08:00 - 10:00 del mismo grupo");

        verify(horarioRepository, never()).saveAndFlush(any(Horario.class));
    }

    @Test
    void registrar_grupoInexistente_lanzaRecursoNoEncontradoException() {
        // Arrange
        HorariosRequest requestGrupoFalso = new HorariosRequest(9L, "Lunes", "08:00", "10:00");
        when(grupoRepository.findById(anyLong())).thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> horariosService.registrar(requestGrupoFalso))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessageContaining("Grupo no encontrado con id: 9");

        verify(horarioRepository, never()).saveAndFlush(any(Horario.class));
    }

    // ---------- obtenerPorId() ----------

    @Test
    void obtenerPorId_horarioExistente_retornaHorario() {
        // Arrange
        when(horarioRepository.findById(1L)).thenReturn(Optional.of(horario));

        // Act
        HorariosResponse resultado = horariosService.obtenerPorId(1L);

        // Assert
        assertThat(resultado.id()).isEqualTo(1L);
        assertThat(resultado.horario()).isEqualTo("Lunes 08:00 - 10:00");
        assertThat(resultado.grupo().curso()).isEqualTo("Historia");
    }

    @Test
    void obtenerPorId_idInexistente_lanzaRecursoNoEncontradoException() {
        // Arrange
        when(horarioRepository.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> horariosService.obtenerPorId(99L))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessageContaining("Horario no encontrado con id: 99");
    }

    // ---------- listar() ----------

    @Test
    void listar_conHorarios_retornaLista() {
        // Arrange
        when(horarioRepository.findAll()).thenReturn(List.of(horario));

        // Act
        List<HorariosResponse> resultado = horariosService.listar();

        // Assert
        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).horario()).isEqualTo("Lunes 08:00 - 10:00");
    }

    // ---------- actualizar() ----------

    @Test
    void actualizar_datosValidos_actualizaHorario() {
        // Arrange: mueve el horario a MARTES 10:00-12:00
        HorariosRequest requestNuevo = new HorariosRequest(1L, "Martes", "10:00", "12:00");

        when(horarioRepository.findById(1L)).thenReturn(Optional.of(horario));
        when(grupoRepository.findById(1L)).thenReturn(Optional.of(grupo));

        // El horario mismo viene en las consultas pero exceptoId lo excluye (no se traslapa consigo mismo)
        when(horarioRepository.findByGrupoId(1L)).thenReturn(List.of(horario));
        when(horarioRepository.findByGrupoAulaIdAndGrupoPeriodo(1L, "2026-01"))
                .thenReturn(List.of(horario));

        // Act
        HorariosResponse resultado = horariosService.actualizar(requestNuevo, 1L);

        // Assert
        assertThat(resultado.horario()).isEqualTo("Martes 10:00 - 12:00");
        assertThat(horario.getDiaSemana()).isEqualTo(DiaSemana.MARTES);
    }

    @Test
    void actualizar_mismoGrupoDatosIgualesExceptoPeriodo_actualizaExitosamente() {
        // Arrange: se mueve el horario al grupo del periodo 2026-02 con aula, dia y horas iguales
        HorariosRequest requestOtroPeriodo = new HorariosRequest(2L, "Lunes", "08:00", "10:00");

        when(horarioRepository.findById(1L)).thenReturn(Optional.of(horario));
        when(grupoRepository.findById(2L)).thenReturn(Optional.of(grupoOtroPeriodo));
        when(horarioRepository.findByGrupoId(2L)).thenReturn(List.of());
        when(horarioRepository.findByGrupoAulaIdAndGrupoPeriodo(1L, "2026-02"))
                .thenReturn(List.of());

        // Act
        HorariosResponse resultado = horariosService.actualizar(requestOtroPeriodo, 1L);

        // Assert
        assertThat(resultado.grupo().periodo()).isEqualTo("2026-02");
        assertThat(horario.getGrupo()).isSameAs(grupoOtroPeriodo);
    }

    @Test
    void actualizar_horaInicioMayorAHoraFin_lanzaDatoInvalidoException() {
        // Arrange: 10:00 -> 08:00 en el mismo horario
        HorariosRequest requestInvertido = new HorariosRequest(1L, "Lunes", "10:00", "08:00");

        when(horarioRepository.findById(1L)).thenReturn(Optional.of(horario));
        when(grupoRepository.findById(1L)).thenReturn(Optional.of(grupo));
        when(horarioRepository.findByGrupoId(1L)).thenReturn(List.of());
        when(horarioRepository.findByGrupoAulaIdAndGrupoPeriodo(anyLong(), anyString()))
                .thenReturn(List.of());

        // Act + Assert
        assertThatThrownBy(() -> horariosService.actualizar(requestInvertido, 1L))
                .isInstanceOf(DatoInvalidoException.class)
                .hasMessage("La hora de fin debe ser posterior a la hora de inicio");

        // El horario conserva sus horas originales
        assertThat(horario.getHoraInicio()).isEqualTo("08:00");
        assertThat(horario.getHoraFin()).isEqualTo("10:00");
    }

    @Test
    void actualizar_aulaOcupadaPorOtroGrupo_lanzaConflictoException() {
        // Arrange: intenta 09:00-11:00 pero otro grupo del aula tiene 10:00-12:00
        HorariosRequest requestNuevasHoras = new HorariosRequest(1L, "Lunes", "09:00", "11:00");

        Horario ocupandoAula = Horario.builder()
                .id(7L)
                .grupo(grupoDeOtro)
                .diaSemana(DiaSemana.LUNES)
                .horaInicio("10:00")
                .horaFin("12:00")
                .build();

        when(horarioRepository.findById(1L)).thenReturn(Optional.of(horario));
        when(grupoRepository.findById(1L)).thenReturn(Optional.of(grupo));
        when(horarioRepository.findByGrupoId(1L)).thenReturn(List.of());
        when(horarioRepository.findByGrupoAulaIdAndGrupoPeriodo(1L, "2026-01"))
                .thenReturn(List.of(ocupandoAula));

        // Act + Assert
        assertThatThrownBy(() -> horariosService.actualizar(requestNuevasHoras, 1L))
                .isInstanceOf(ConflictoException.class)
                .hasMessage("El aula Aula 101 ya esta ocupada: Lunes 10:00 - 12:00");

        assertThat(horario.getHoraInicio()).isEqualTo("08:00");
    }

    @Test
    void actualizar_idInexistente_lanzaRecursoNoEncontradoException() {
        // Arrange
        when(horarioRepository.findById(anyLong())).thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> horariosService.actualizar(request, 99L))
                .isInstanceOf(RecursoNoEncontradoException.class);

        verify(horarioRepository, never()).saveAndFlush(any(Horario.class));
    }

    // ---------- eliminar() ----------

    @Test
    void eliminar_horarioExistente_eliminaHorario() {
        // Arrange
        when(horarioRepository.findById(1L)).thenReturn(Optional.of(horario));

        // Act
        horariosService.eliminar(1L);

        // Assert
        verify(horarioRepository).delete(horario);
    }

    @Test
    void eliminar_idInexistente_lanzaRecursoNoEncontradoException() {
        // Arrange
        when(horarioRepository.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> horariosService.eliminar(99L))
                .isInstanceOf(RecursoNoEncontradoException.class);

        verify(horarioRepository, never()).delete(any(Horario.class));
    }
}
