package br.kaizen.ConectaLar.DTO;

import java.time.LocalDate;

public class PrestadorCadastroRequest {

    private String nome;
    private LocalDate dataNascimento;
    private String cpf;
    private String telefone;
    private String email;
    private String senha;
    private Long comunidadeId;
    private String tipoChavePix;
    private String chavePix;

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public LocalDate getDataNascimento() {
        return dataNascimento;
    }

    public void setDataNascimento(LocalDate dataNascimento) {
        this.dataNascimento = dataNascimento;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public Long getComunidadeId() {
        return comunidadeId;
    }

    public void setComunidadeId(Long comunidadeId) {
        this.comunidadeId = comunidadeId;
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