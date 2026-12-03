
package br.kaizen.ConectaLar.DTO;

import java.time.LocalDate;

public class PagamentoMensalRequest {

    private Long usuarioId;
    private Long prestadorComunidadeId;
    private LocalDate competencia;

    public Long getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
    }

    public Long getPrestadorComunidadeId() {
        return prestadorComunidadeId;
    }

    public void setPrestadorComunidadeId(
            Long prestadorComunidadeId) {
        this.prestadorComunidadeId =
                prestadorComunidadeId;
    }

    public LocalDate getCompetencia() {
        return competencia;
    }

    public void setCompetencia(LocalDate competencia) {
        this.competencia = competencia;
    }
}
