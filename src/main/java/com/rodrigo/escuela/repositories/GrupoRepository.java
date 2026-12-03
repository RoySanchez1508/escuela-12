package com.rodrigo.escuela.repositories;

import com.rodrigo.escuela.entities.Grupo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GrupoRepository extends JpaRepository<Grupo, Long> {

    boolean existsByMaestroId(Long idMaestro);

    boolean existsByAulaId(Long idAula);

    boolean existsByCursoId(Long idCurso);

    boolean existsByCursoIdAndMaestroIdAndAulaIdAndPeriodoIgnoreCase(
            Long idCurso, Long idMaestro, Long idAula, String idPeriodo);

    boolean existsByCursoIdAndMaestroIdAndAulaIdAndPeriodoIgnoreCaseAndIdNot(
            Long idCurso, Long idMaestro, Long idAula, String idPeriodo, Long id);

}
