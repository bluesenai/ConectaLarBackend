
package br.kaizen.ConectaLar.DTO;

public class MensagemRequest {

    private Long comunidadeId;
    private String texto;

    public MensagemRequest() {
    }

    public Long getComunidadeId() {
        return comunidadeId;
    }

    public void setComunidadeId(Long comunidadeId) {
        this.comunidadeId = comunidadeId;
    }

    public String getTexto() {
        return texto;
    }

    public void setTexto(String texto) {
        this.texto = texto;
    }
}
