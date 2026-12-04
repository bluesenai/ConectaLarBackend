
package br.kaizen.ConectaLar.service;

import br.kaizen.ConectaLar.DTO.PrestadorCadastroRequest;
import br.kaizen.ConectaLar.model.Comunidade;
import br.kaizen.ConectaLar.model.PrestadorComunidade;
import br.kaizen.ConectaLar.model.PrestadorServico;
import br.kaizen.ConectaLar.DTO.PrestadorComunidadeResponse;
import br.kaizen.ConectaLar.repository.ComunidadeRepository;
import br.kaizen.ConectaLar.repository.PrestadorComunidadeRepository;
import br.kaizen.ConectaLar.repository.PrestadorServicoRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PrestadorServicoService {

    private final PrestadorServicoRepository prestadorRepository;
    private final ComunidadeRepository comunidadeRepository;
    private final PrestadorComunidadeRepository prestadorComunidadeRepository;
    private final PasswordEncoder passwordEncoder;

    public PrestadorServicoService(
            PrestadorServicoRepository prestadorRepository,
            ComunidadeRepository comunidadeRepository,
            PrestadorComunidadeRepository prestadorComunidadeRepository,
            PasswordEncoder passwordEncoder) {

        this.prestadorRepository = prestadorRepository;
        this.comunidadeRepository = comunidadeRepository;
        this.prestadorComunidadeRepository = prestadorComunidadeRepository;
        this.passwordEncoder = passwordEncoder;
    }
    
    public PrestadorServico autenticar(String email, String senha) {

    if (email == null || senha == null) {
        return null;
    }

    PrestadorServico prestador = prestadorRepository
            .findByEmail(email)
            .orElse(null);

    if (prestador == null) {
        return null;
    }

    boolean senhaCorreta = passwordEncoder.matches(
            senha,
            prestador.getSenha()
    );

    if (!senhaCorreta) {
        return null;
    }

    return prestador;
}
  
    @Transactional
    public PrestadorServico cadastrar(PrestadorCadastroRequest request) {

        if (request.getTipoChavePix() == null
        || request.getTipoChavePix().isBlank()) {
    throw new RuntimeException("Informe o tipo da chave PIX");
}

if (request.getChavePix() == null
        || request.getChavePix().isBlank()) {
    throw new RuntimeException("Informe a chave PIX");
}
        
        if (prestadorRepository.existsByCpf(request.getCpf())) {
            throw new RuntimeException("Este CPF já está cadastrado");
        }

        if (prestadorRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Este e-mail já está cadastrado");
        }

        if (request.getComunidadeId() == null) {
            throw new RuntimeException(
                    "Selecione uma comunidade para realizar as rondas");
        }

        Comunidade comunidade = comunidadeRepository
                .findById(request.getComunidadeId())
                .orElseThrow(() ->
                        new RuntimeException("Comunidade não encontrada"));

        PrestadorServico prestador = new PrestadorServico();

        prestador.setNome(request.getNome());
        prestador.setDataNascimento(request.getDataNascimento());
        prestador.setCpf(request.getCpf());
        prestador.setTelefone(request.getTelefone());
        prestador.setEmail(request.getEmail());
        prestador.setSenha(
                passwordEncoder.encode(request.getSenha()));

        prestador = prestadorRepository.save(prestador);

       PrestadorComunidade vinculo = new PrestadorComunidade();

vinculo.setPrestador(prestador);
vinculo.setComunidade(comunidade);
vinculo.setTipoChavePix(request.getTipoChavePix());
vinculo.setChavePix(request.getChavePix());

prestadorComunidadeRepository.save(vinculo);

        return prestador;
    }

    @Transactional
public PrestadorComunidade adicionarComunidade(
        String emailPrestador,
        Long comunidadeId,
        String tipoChavePix,
        String chavePix) {

    PrestadorServico prestador = prestadorRepository
            .findByEmail(emailPrestador)
            .orElseThrow(() ->
                    new RuntimeException("Prestador não encontrado"));

    Comunidade comunidade = comunidadeRepository
            .findById(comunidadeId)
            .orElseThrow(() ->
                    new RuntimeException("Comunidade não encontrada"));

    if (prestadorComunidadeRepository
            .existsByPrestadorIdAndComunidadeId(
                    prestador.getId(), comunidade.getId())) {
        throw new RuntimeException(
                "Este prestador já está associado a esta comunidade");
    }

    if (tipoChavePix == null || tipoChavePix.isBlank()) {
        throw new RuntimeException("Informe o tipo da chave PIX");
    }

    if (chavePix == null || chavePix.isBlank()) {
        throw new RuntimeException("Informe a chave PIX");
    }

    PrestadorComunidade vinculo = new PrestadorComunidade();

    vinculo.setPrestador(prestador);
    vinculo.setComunidade(comunidade);
    vinculo.setTipoChavePix(tipoChavePix);
    vinculo.setChavePix(chavePix);

    return prestadorComunidadeRepository.save(vinculo);
}

    
public List<PrestadorComunidadeResponse> listarComunidades(
        String emailPrestador) {

    PrestadorServico prestador = prestadorRepository
            .findByEmail(emailPrestador)
            .orElseThrow(() ->
                    new RuntimeException("Prestador não encontrado"));

    return prestadorComunidadeRepository
            .findByPrestadorId(prestador.getId())
            .stream()
            .map(vinculo -> new PrestadorComunidadeResponse(
                    vinculo.getId(),
                    vinculo.getComunidade().getId()))
            .toList();
}
}
