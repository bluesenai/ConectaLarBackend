
package br.kaizen.ConectaLar.service;

import br.kaizen.ConectaLar.DTO.MensagemResponse;
import br.kaizen.ConectaLar.model.Mensagem;
import br.kaizen.ConectaLar.model.PrestadorComunidade;
import br.kaizen.ConectaLar.model.PrestadorServico;
import br.kaizen.ConectaLar.model.Usuario;
import br.kaizen.ConectaLar.repository.MensagemRepository;
import br.kaizen.ConectaLar.repository.PrestadorComunidadeRepository;
import br.kaizen.ConectaLar.repository.PrestadorServicoRepository;
import br.kaizen.ConectaLar.repository.UsuarioRepository;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class MensagemService {

    private final MensagemRepository mensagemRepository;
    private final UsuarioRepository usuarioRepository;
    private final PrestadorServicoRepository prestadorRepository;
    private final PrestadorComunidadeRepository prestadorComunidadeRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public MensagemService(
            MensagemRepository mensagemRepository,
            UsuarioRepository usuarioRepository,
            PrestadorServicoRepository prestadorRepository,
            PrestadorComunidadeRepository prestadorComunidadeRepository,
            SimpMessagingTemplate messagingTemplate) {

        this.mensagemRepository = mensagemRepository;
        this.usuarioRepository = usuarioRepository;
        this.prestadorRepository = prestadorRepository;
        this.prestadorComunidadeRepository = prestadorComunidadeRepository;
        this.messagingTemplate = messagingTemplate;
    }

    // ENVIO DE MENSAGEM DO MORADOR
    public MensagemResponse enviarMensagem(Long usuarioId, String texto) {

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() ->
                        new RuntimeException("Usuário não encontrado"));

        if (usuario.getComunidade() == null) {
            throw new RuntimeException(
                    "Usuário não pertence a nenhuma comunidade");
        }

        validarTexto(texto);

        Mensagem mensagem = new Mensagem();
        mensagem.setTexto(texto.trim());
        mensagem.setDataHora(LocalDateTime.now());
        mensagem.setUsuario(usuario);
        mensagem.setComunidade(usuario.getComunidade());
        mensagem.setTipoRemetente("MORADOR");

        Mensagem salva = mensagemRepository.save(mensagem);

        MensagemResponse resposta = converterParaResponse(salva);

        publicarMensagem(
                usuario.getComunidade().getId(),
                resposta);

        return resposta;
    }

    // CONSULTA DE MENSAGENS DO MORADOR
    public List<MensagemResponse> buscarMensagens(Long usuarioId) {

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() ->
                        new RuntimeException("Usuário não encontrado"));

        if (usuario.getComunidade() == null) {
            throw new RuntimeException(
                    "Usuário não pertence a nenhuma comunidade");
        }

        return buscarPorComunidade(usuario.getComunidade().getId());
    }

    // ENVIO DE MENSAGEM DO PRESTADOR
    public MensagemResponse enviarMensagemPrestador(
            Long prestadorId,
            Long comunidadeId,
            String texto) {

        PrestadorServico prestador = prestadorRepository
                .findById(prestadorId)
                .orElseThrow(() ->
                        new RuntimeException("Prestador não encontrado"));

        PrestadorComunidade vinculo =
                prestadorComunidadeRepository
                        .findByPrestadorIdAndComunidadeId(
                                prestador.getId(),
                                comunidadeId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Prestador não está vinculado a essa comunidade"));

        validarTexto(texto);

        Mensagem mensagem = new Mensagem();
        mensagem.setTexto(texto.trim());
        mensagem.setDataHora(LocalDateTime.now());
        mensagem.setPrestador(prestador);
        mensagem.setComunidade(vinculo.getComunidade());
        mensagem.setTipoRemetente("PRESTADOR");

        Mensagem salva = mensagemRepository.save(mensagem);

        MensagemResponse resposta = converterParaResponse(salva);

        publicarMensagem(comunidadeId, resposta);

        return resposta;
    }

    // CONSULTA DE MENSAGENS DO PRESTADOR
    public List<MensagemResponse> buscarMensagensPrestador(
            Long prestadorId,
            Long comunidadeId) {

        prestadorRepository.findById(prestadorId)
                .orElseThrow(() ->
                        new RuntimeException("Prestador não encontrado"));

        prestadorComunidadeRepository
                .findByPrestadorIdAndComunidadeId(
                        prestadorId,
                        comunidadeId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Prestador não está vinculado a essa comunidade"));

        return buscarPorComunidade(comunidadeId);
    }

    // PUBLICAÇÃO EM TEMPO REAL
    private void publicarMensagem(
            Long comunidadeId,
            MensagemResponse mensagem) {

        String destino =
                "/topic/comunidade/" + comunidadeId + "/mensagens";

        messagingTemplate.convertAndSend(destino, mensagem);
    }

    // HISTÓRICO COMPARTILHADO DA COMUNIDADE
    private List<MensagemResponse> buscarPorComunidade(
            Long comunidadeId) {

        List<Mensagem> mensagens =
                mensagemRepository
                        .findByComunidadeIdOrderByDataHoraAsc(
                                comunidadeId);

        return mensagens.stream()
                .map(this::converterParaResponse)
                .toList();
    }

    private void validarTexto(String texto) {

        if (texto == null || texto.trim().isEmpty()) {
            throw new RuntimeException(
                    "A mensagem não pode estar vazia");
        }
    }

    private MensagemResponse converterParaResponse(
            Mensagem mensagem) {

        Long usuarioId = null;
        Long prestadorId = null;
        String nomeRemetente = null;
        String tipoRemetente = mensagem.getTipoRemetente();

        if (mensagem.getUsuario() != null) {
            usuarioId = mensagem.getUsuario().getId();
            nomeRemetente = mensagem.getUsuario().getNome();

            if (tipoRemetente == null) {
                tipoRemetente = "MORADOR";
            }
        }

        if (mensagem.getPrestador() != null) {
            prestadorId = mensagem.getPrestador().getId();
            nomeRemetente = mensagem.getPrestador().getNome();
            tipoRemetente = "PRESTADOR";
        }

        return new MensagemResponse(
                mensagem.getId(),
                mensagem.getTexto(),
                mensagem.getDataHora(),
                usuarioId,
                prestadorId,
                nomeRemetente,
                tipoRemetente
        );
    }
}
