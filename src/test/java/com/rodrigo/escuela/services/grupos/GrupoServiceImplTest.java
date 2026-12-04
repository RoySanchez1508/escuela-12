package com.rodrigo.escuela.services.grupos;

import com.rodrigo.escuela.dto.grupos.GruposRequest;
import com.rodrigo.escuela.dto.grupos.GruposResponse;
import com.rodrigo.escuela.entities.Aula;
import com.rodrigo.escuela.entities.Curso;
import com.rodrigo.escuela.entities.Grupo;
import com.rodrigo.escuela.entities.Maestro;
import com.rodrigo.escuela.exceptions.ConflictoException;
import com.rodrigo.escuela.exceptions.EntidadRelacionadaException;
import com.rodrigo.escuela.exceptions.RecursoNoEncontradoException;
import com.rodrigo.escuela.mappers.GrupoMapper;
import com.rodrigo.escuela.repositories.AulaRepository;
import com.rodrigo.escuela.repositories.CursoRepository;
import com.rodrigo.escuela.repositories.GrupoRepository;
import com.rodrigo.escuela.repositories.HorarioRepository;
import com.rodrigo.escuela.repositories.InscripcionRepository;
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
public class GrupoServiceImplTest {

    @Mock
    private GrupoRepository grupoRepository;

    @Mock
    private GrupoMapper grupoMapper;

    @Mock
    private MaestroRepository maestroRepository;

    @Mock
    private CursoRepository cursoRepository;

    @Mock
    private AulaRepository aulaRepository;

    @Mock
    private InscripcionRepository inscripcionRepository;

    @Mock
    private HorarioRepository horarioRepository;

    @InjectMocks
    private GrupoServiceImpl grupoService;

    //constantes
    private Curso curso;
    private Maestro maestro;
    private Aula aula;
    private Grupo grupo;
    private GruposResponse grupoResponse;
    private GruposRequest request;

    //Cargar valores antes de cada test
    @BeforeEach
    void setUp() {
        curso = Curso.create("Historia", "Curso de historia universal", 8);

        maestro = Maestro.builder()
                .id(1L)
                .nombre("Ossciel")
                .apellidoPaterno("Acevedo")
                .apellidoMaterno("Herrera")
                .email("ossciel.herrera@gmail.com")
                .telefono("5512345678")
                .build();

        aula = Aula.builder()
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

        grupoResponse = new GruposResponse(
                1L, null, null, null, List.of("Lunes 08:00 - 10:00"), "2026-01");

        request = new GruposRequest(1L, 1L, 1L, "2026-01");
    }

    // ---------- listar() ----------

    @Test
    void listar_debeRetornarListaDeGrupos_cuandoExistenRegistros() {
        // Arrange
        when(grupoRepository.findAll()).thenReturn(List.of(grupo));
        when(grupoMapper.entidadAResponse(grupo)).thenReturn(grupoResponse);

        // Act
        List<GruposResponse> resultado = grupoService.listar();

        // Assert
        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).periodo()).isEqualTo("2026-01");

        verify(grupoRepository).findAll();
    }

    // ---------- obtenerPorId() ----------

    @Test
    void obtenerPorId_debeRetornarGrupo_cuandoExiste() {
        // Arrange
        when(grupoRepository.findById(1L)).thenReturn(Optional.of(grupo));
        when(grupoMapper.entidadAResponse(grupo)).thenReturn(grupoResponse);

        // Act
        GruposResponse resultado = grupoService.obtenerPorId(1L);

        // Assert
        assertThat(resultado).isEqualTo(grupoResponse);
    }

    @Test
    void obtenerPorId_debeLanzarExcepcion_cuandoNoExiste() {
        // Arrange
        when(grupoRepository.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> grupoService.obtenerPorId(99L))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessageContaining("Grupo no encontrado con id: 99");
    }

    // ---------- registrar() ----------

    @Test
    void registrar_datosValidos_registraGrupo() {
        // Arrange: la combinacion curso+maestro+aula+periodo no existe
        when(grupoRepository.existsByCursoIdAndMaestroIdAndAulaIdAndPeriodoIgnoreCase(
                1L, 1L, 1L, "2026-01")).thenReturn(false);
        when(grupoMapper.requestAEntidad(request)).thenReturn(grupo);
        when(grupoMapper.entidadAResponse(grupo)).thenReturn(grupoResponse);

        // Act
        GruposResponse resultado = grupoService.registrar(request);

        // Assert
        assertThat(resultado).isEqualTo(grupoResponse);
        verify(grupoRepository).saveAndFlush(grupo);
    }

    @Test
    void registrar_periodoFormatoValido_registraGrupo() {
        // Arrange: periodo con mes en dos digitos
        GruposRequest requestPeriodo = new GruposRequest(1L, 1L, 1L, "2026-12");

        Grupo grupoDiciembre = Grupo.builder()
                .id(2L)
                .curso(curso)
                .maestro(maestro)
                .aula(aula)
                .periodo("2026-12")
                .build();

        when(grupoRepository.existsByCursoIdAndMaestroIdAndAulaIdAndPeriodoIgnoreCase(
                1L, 1L, 1L, "2026-12")).thenReturn(false);
        when(grupoMapper.requestAEntidad(requestPeriodo)).thenReturn(grupoDiciembre);
        when(grupoMapper.entidadAResponse(grupoDiciembre)).thenReturn(new GruposResponse(
                2L, null, null, null, List.of(), "2026-12"));

        // Act
        GruposResponse resultado = grupoService.registrar(requestPeriodo);

        // Assert
        assertThat(resultado.periodo()).isEqualTo("2026-12");
        verify(grupoRepository).saveAndFlush(grupoDiciembre);
    }

    @Test
    void registrar_combinacionDuplicada_lanzaConflictoException() {
        // Arrange
        when(grupoRepository.existsByCursoIdAndMaestroIdAndAulaIdAndPeriodoIgnoreCase(
                1L, 1L, 1L, "2026-01")).thenReturn(true);

        // Act + Assert
        assertThatThrownBy(() -> grupoService.registrar(request))
                .isInstanceOf(ConflictoException.class)
                .hasMessage("Ya existe un grupo con los registros");

        verify(grupoRepository, never()).saveAndFlush(any(Grupo.class));
    }

    // ---------- actualizar() ----------

    @Test
    void actualizar_datosValidos_actualizaGrupo() {
        // Arrange: la busqueda usa IdNot, por eso el propio grupo no se conflicto
        when(grupoRepository.findById(1L)).thenReturn(Optional.of(grupo));
        when(grupoRepository.existsByCursoIdAndMaestroIdAndAulaIdAndPeriodoIgnoreCaseAndIdNot(
                2L, 1L, 1L, "2026-02", 1L)).thenReturn(false);
        when(cursoRepository.findById(2L)).thenReturn(Optional.of(curso));
        when(maestroRepository.findById(1L)).thenReturn(Optional.of(maestro));
        when(aulaRepository.findById(1L)).thenReturn(Optional.of(aula));
        when(grupoMapper.entidadAResponse(grupo)).thenReturn(grupoResponse);

        GruposRequest requestNuevo = new GruposRequest(2L, 1L, 1L, "2026-02");

        // Act
        GruposResponse resultado = grupoService.actualizar(requestNuevo, 1L);

        // Assert
        assertThat(resultado).isEqualTo(grupoResponse);
        assertThat(grupo.getPeriodo()).isEqualTo("2026-02");
        verify(grupoRepository).saveAndFlush(grupo);
    }

    @Test
    void actualizar_combinacionDeOtroGrupo_lanzaConflictoException() {
        // Arrange: la combinacion pertenece a otro grupo (idNot la encuentra)
        when(grupoRepository.findById(1L)).thenReturn(Optional.of(grupo));
        when(grupoRepository.existsByCursoIdAndMaestroIdAndAulaIdAndPeriodoIgnoreCaseAndIdNot(
                1L, 1L, 1L, "2026-01", 1L)).thenReturn(true);

        // Act + Assert
        assertThatThrownBy(() -> grupoService.actualizar(request, 1L))
                .isInstanceOf(ConflictoException.class)
                .hasMessage("Ya existe un grupo con los registros");

        verify(grupoRepository, never()).saveAndFlush(any(Grupo.class));
    }

    @Test
    void actualizar_cursoInexistente_lanzaRecursoNoEncontradoException() {
        // Arrange: la combinacion es libre pero el curso ya no existe
        when(grupoRepository.findById(1L)).thenReturn(Optional.of(grupo));
        when(grupoRepository.existsByCursoIdAndMaestroIdAndAulaIdAndPeriodoIgnoreCaseAndIdNot(
                9L, 1L, 1L, "2026-01", 1L)).thenReturn(false);
        when(cursoRepository.findById(9L)).thenReturn(Optional.empty());

        GruposRequest requestCursoInexistente = new GruposRequest(9L, 1L, 1L, "2026-01");

        // Act + Assert
        assertThatThrownBy(() -> grupoService.actualizar(requestCursoInexistente, 1L))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessageContaining("Curso no encontrado con id: 9");

        verify(grupoRepository, never()).saveAndFlush(any(Grupo.class));
    }

    @Test
    void actualizar_debeLanzarExcepcion_cuandoNoExiste() {
        // Arrange
        when(grupoRepository.findById(anyLong())).thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> grupoService.actualizar(request, 99L))
                .isInstanceOf(RecursoNoEncontradoException.class);

        verify(grupoRepository, never()).saveAndFlush(any(Grupo.class));
    }

    // ---------- eliminar() ----------

    @Test
    void eliminar_sinInscripcionesNiHorarios_eliminaGrupo() {
        // Arrange
        when(grupoRepository.findById(1L)).thenReturn(Optional.of(grupo));
        when(inscripcionRepository.existsByGrupoId(1L)).thenReturn(false);
        when(horarioRepository.existsByGrupoId(1L)).thenReturn(false);

        // Act
        grupoService.eliminar(1L);

        // Assert
        verify(grupoRepository).delete(grupo);
        verify(grupoRepository).flush();
    }

    @Test
    void eliminar_conInscripciones_lanzaEntidadRelacionadaException() {
        // Arrange
        when(grupoRepository.findById(1L)).thenReturn(Optional.of(grupo));
        when(inscripcionRepository.existsByGrupoId(1L)).thenReturn(true);

        // Act + Assert
        assertThatThrownBy(() -> grupoService.eliminar(1L))
                .isInstanceOf(EntidadRelacionadaException.class)
                .hasMessageContaining("tiene inscripciones y horarios asignados");

        verify(grupoRepository, never()).delete(any(Grupo.class));
    }

    @Test
    void eliminar_conHorarios_lanzaEntidadRelacionadaException() {
        // Arrange: sin inscripciones pero con horarios
        when(grupoRepository.findById(1L)).thenReturn(Optional.of(grupo));
        when(inscripcionRepository.existsByGrupoId(1L)).thenReturn(false);
        when(horarioRepository.existsByGrupoId(1L)).thenReturn(true);

        // Act + Assert
        assertThatThrownBy(() -> grupoService.eliminar(1L))
                .isInstanceOf(EntidadRelacionadaException.class)
                .hasMessageContaining("tiene inscripciones y horarios asignados");

        verify(grupoRepository, never()).delete(any(Grupo.class));
    }

    @Test
    void eliminar_debeLanzarExcepcion_cuandoNoExiste() {
        // Arrange
        when(grupoRepository.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> grupoService.eliminar(99L))
                .isInstanceOf(RecursoNoEncontradoException.class);

        verify(grupoRepository, never()).delete(any(Grupo.class));
    }
}
