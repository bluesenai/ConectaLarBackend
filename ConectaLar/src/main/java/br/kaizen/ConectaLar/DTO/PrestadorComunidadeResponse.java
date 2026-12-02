
package br.kaizen.ConectaLar.DTO;

public class PrestadorComunidadeResponse {

    private Long vinculoId;
    private Long comunidadeId;

    public PrestadorComunidadeResponse() {
    }

    public PrestadorComunidadeResponse(
            Long vinculoId,
            Long comunidadeId) {
        this.vinculoId = vinculoId;
        this.comunidadeId = comunidadeId;
    }

    public Long getVinculoId() {
        return vinculoId;
    }

    public void setVinculoId(Long vinculoId) {
        this.vinculoId = vinculoId;
    }

    public Long getComunidadeId() {
        return comunidadeId;
    }

    public void setComunidadeId(Long comunidadeId) {
        this.comunidadeId = comunidadeId;
    }
}
