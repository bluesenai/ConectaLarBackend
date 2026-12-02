
package br.kaizen.ConectaLar.DTO;

import java.time.LocalDateTime;

public class MensagemResponse {

    private Long id;
    private String texto;
    private LocalDateTime dataHora;

    private Long usuarioId;
    private Long prestadorId;

    private String nomeUsuario;
    private String tipoRemetente;

    public MensagemResponse() {
    }

    public MensagemResponse(
            Long id,
            String texto,
            LocalDateTime dataHora,
            Long usuarioId,
            Long prestadorId,
            String nomeUsuario,
            String tipoRemetente) {

        this.id = id;
        this.texto = texto;
        this.dataHora = dataHora;
        this.usuarioId = usuarioId;
        this.prestadorId = prestadorId;
        this.nomeUsuario = nomeUsuario;
        this.tipoRemetente = tipoRemetente;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTexto() {
        return texto;
    }

    public void setTexto(String texto) {
        this.texto = texto;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public void setDataHora(LocalDateTime dataHora) {
        this.dataHora = dataHora;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
    }

    public Long getPrestadorId() {
        return prestadorId;
    }

    public void setPrestadorId(Long prestadorId) {
        this.prestadorId = prestadorId;
    }

    public String getNomeUsuario() {
        return nomeUsuario;
    }

    public void setNomeUsuario(String nomeUsuario) {
        this.nomeUsuario = nomeUsuario;
    }

    public String getTipoRemetente() {
        return tipoRemetente;
    }

    public void setTipoRemetente(String tipoRemetente) {
        this.tipoRemetente = tipoRemetente;
    }
}
