
package br.kaizen.ConectaLar.model;

import jakarta.persistence.*;

@Entity
@Table(
    name = "prestador_comunidade",
    uniqueConstraints = {
        @UniqueConstraint(
            columnNames = {"prestador_id", "comunidade_id"}
        )
    }
)
public class PrestadorComunidade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "prestador_id", nullable = false)
    private PrestadorServico prestador;

    @ManyToOne(optional = false)
    @JoinColumn(name = "comunidade_id", nullable = false)
    private Comunidade comunidade;
    
    @Column(name = "tipo_chave_pix")
private String tipoChavePix;

@Column(name = "chave_pix")
private String chavePix;

    public PrestadorComunidade() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public PrestadorServico getPrestador() {
        return prestador;
    }

    public void setPrestador(PrestadorServico prestador) {
        this.prestador = prestador;
    }

    public Comunidade getComunidade() {
        return comunidade;
    }

    public void setComunidade(Comunidade comunidade) {
        this.comunidade = comunidade;
    }
    public String getTipoChavePix() {
    return tipoChavePix;
}

public void setTipoChavePix(String tipoChavePix) {
    this.tipoChavePix = tipoChavePix;
}

public String getChavePix() {
    return chavePix;
}

public void setChavePix(String chavePix) {
    this.chavePix = chavePix;
}
}
