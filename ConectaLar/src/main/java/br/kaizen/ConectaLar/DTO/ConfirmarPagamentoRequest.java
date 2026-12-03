package br.kaizen.ConectaLar.DTO;

public class ConfirmarPagamentoRequest {

    private Long prestadorId;

    public ConfirmarPagamentoRequest() {
    }

    public Long getPrestadorId() {
        return prestadorId;
    }

    public void setPrestadorId(Long prestadorId) {
        this.prestadorId = prestadorId;
    }
}