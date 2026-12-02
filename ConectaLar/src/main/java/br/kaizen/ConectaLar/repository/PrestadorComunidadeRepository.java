
package br.kaizen.ConectaLar.repository;

import br.kaizen.ConectaLar.model.PrestadorComunidade;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PrestadorComunidadeRepository
        extends JpaRepository<PrestadorComunidade, Long> {

    List<PrestadorComunidade> findByPrestadorId(Long prestadorId);

    List<PrestadorComunidade> findByComunidadeId(Long comunidadeId);

    Optional<PrestadorComunidade> findByPrestadorIdAndComunidadeId(
            Long prestadorId,
            Long comunidadeId);

    boolean existsByPrestadorIdAndComunidadeId(
            Long prestadorId,
            Long comunidadeId);
}
