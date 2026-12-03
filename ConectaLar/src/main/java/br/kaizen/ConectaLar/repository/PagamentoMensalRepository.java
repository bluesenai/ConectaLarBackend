
package br.kaizen.ConectaLar.repository;

import br.kaizen.ConectaLar.model.PagamentoMensal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface PagamentoMensalRepository
        extends JpaRepository<PagamentoMensal, Long> {

    boolean existsByUsuario_IdAndPrestadorComunidade_IdAndCompetencia(
            Long usuarioId,
            Long prestadorComunidadeId,
            LocalDate competencia
    );

    Optional<PagamentoMensal>
    findByUsuario_IdAndPrestadorComunidade_IdAndCompetencia(
            Long usuarioId,
            Long prestadorComunidadeId,
            LocalDate competencia
    );

    List<PagamentoMensal>
    findByUsuario_IdOrderByCompetenciaDesc(Long usuarioId);

List<PagamentoMensal> findByUsuario_IdAndCompetencia(
        Long usuarioId,
        LocalDate competencia);
}
