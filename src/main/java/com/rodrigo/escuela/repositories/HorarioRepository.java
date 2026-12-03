package com.rodrigo.escuela.repositories;

import com.rodrigo.escuela.entities.Horario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HorarioRepository extends JpaRepository<Horario, Long> {

    boolean existsByGrupoId(Long id);

    List<Horario> findByGrupoId(Long grupoId);

    List<Horario> findByGrupoAulaIdAndGrupoPeriodo(Long aulaId, String periodo);
}
