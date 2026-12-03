
package br.kaizen.ConectaLar.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "pagamento_mensal",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_pagamento_usuario_comunidade_mes",
            columnNames = {
                "usuario_id",
                "prestador_comunidade_id",
                "competencia"
            }
        )
    }
)
public class PagamentoMensal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @ManyToOne(optional = false)
    @JoinColumn(
        name = "prestador_comunidade_id",
        nullable = false
    )
    private PrestadorComunidade prestadorComunidade;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal valor;

    // Primeiro dia do mês cobrado
    @Column(nullable = false)
    private LocalDate competencia;

    @Column(nullable = false)
    private LocalDate dataVencimento;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusPagamento status = StatusPagamento.PENDENTE;

    // Cópia dos dados Pix usados nesta cobrança
    @Column(nullable = false)
    private String tipoChavePixDestino;

    @Column(nullable = false)
    private String chavePixDestino;

    @Column(nullable = false)
    private LocalDateTime criadoEm;

    private LocalDateTime dataPagamento;

    public PagamentoMensal() {
    }

    @PrePersist
    protected void prePersist() {
        if (criadoEm == null) {
            criadoEm = LocalDateTime.now();
        }

        if (status == null) {
            status = StatusPagamento.PENDENTE;
        }
    }

    public Long getId() {
        return id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public PrestadorComunidade getPrestadorComunidade() {
        return prestadorComunidade;
    }

    public void setPrestadorComunidade(
            PrestadorComunidade prestadorComunidade) {
        this.prestadorComunidade = prestadorComunidade;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    public LocalDate getCompetencia() {
        return competencia;
    }

    public void setCompetencia(LocalDate competencia) {
        this.competencia = competencia;
    }

    public LocalDate getDataVencimento() {
        return dataVencimento;
    }

    public void setDataVencimento(LocalDate dataVencimento) {
        this.dataVencimento = dataVencimento;
    }

    public StatusPagamento getStatus() {
        return status;
    }

    public void setStatus(StatusPagamento status) {
        this.status = status;
    }

    public String getTipoChavePixDestino() {
        return tipoChavePixDestino;
    }

    public void setTipoChavePixDestino(
            String tipoChavePixDestino) {
        this.tipoChavePixDestino = tipoChavePixDestino;
    }

    public String getChavePixDestino() {
        return chavePixDestino;
    }

    public void setChavePixDestino(String chavePixDestino) {
        this.chavePixDestino = chavePixDestino;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    public LocalDateTime getDataPagamento() {
        return dataPagamento;
    }

    public void setDataPagamento(
            LocalDateTime dataPagamento) {
        this.dataPagamento = dataPagamento;
    }
}
