
package br.kaizen.ConectaLar.service;

import br.kaizen.ConectaLar.model.*;
import br.kaizen.ConectaLar.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
public class PagamentoMensalService {

    private static final BigDecimal VALOR_MENSAL =
            new BigDecimal("40.00");

    private final PagamentoMensalRepository pagamentoRepository;
    private final UsuarioRepository usuarioRepository;
    private final PrestadorComunidadeRepository
            prestadorComunidadeRepository;

    public PagamentoMensalService(
            PagamentoMensalRepository pagamentoRepository,
            UsuarioRepository usuarioRepository,
            PrestadorComunidadeRepository
                    prestadorComunidadeRepository) {

        this.pagamentoRepository = pagamentoRepository;
        this.usuarioRepository = usuarioRepository;
        this.prestadorComunidadeRepository =
                prestadorComunidadeRepository;
    }

    // Criar mensalidade
    @Transactional
    public PagamentoMensal criarMensalidade(
            Long usuarioId,
            Long prestadorComunidadeId,
            LocalDate competencia,
            LocalDate dataVencimento) {

        if (usuarioId == null
                || prestadorComunidadeId == null
                || competencia == null
                || dataVencimento == null) {

            throw new RuntimeException(
                    "Todos os dados da mensalidade são obrigatórios");
        }

        if (competencia.getDayOfMonth() != 1) {
            throw new RuntimeException(
                    "A competência deve ser o primeiro dia do mês");
        }

        if (dataVencimento.isBefore(competencia)) {
            throw new RuntimeException(
                    "O vencimento não pode ser anterior à competência");
        }

        Usuario usuario = usuarioRepository
                .findById(usuarioId)
                .orElseThrow(() ->
                        new RuntimeException("Usuário não encontrado"));

        PrestadorComunidade vinculo =
                prestadorComunidadeRepository
                        .findById(prestadorComunidadeId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Vínculo do prestador com a comunidade não encontrado"));

        // Verifica se o prestador atende à comunidade do usuário
        if (usuario.getComunidade() == null
                || vinculo.getComunidade() == null
                || !Objects.equals(
                        usuario.getComunidade().getId(),
                        vinculo.getComunidade().getId())) {

            throw new RuntimeException(
                    "O prestador não atende à comunidade deste usuário");
        }

        // Verifica se já existe mensalidade para o mês
        boolean jaExiste = pagamentoRepository
                .existsByUsuario_IdAndPrestadorComunidade_IdAndCompetencia(
                        usuarioId,
                        prestadorComunidadeId,
                        competencia
                );

        if (jaExiste) {
            throw new RuntimeException(
                    "Já existe uma mensalidade para este usuário e mês");
        }

        // Verifica se o prestador cadastrou uma chave Pix
        if (vinculo.getChavePix() == null
                || vinculo.getChavePix().isBlank()
                || vinculo.getTipoChavePix() == null
                || vinculo.getTipoChavePix().isBlank()) {

            throw new RuntimeException(
                    "O prestador ainda não cadastrou uma chave Pix válida");
        }

        PagamentoMensal pagamento = new PagamentoMensal();

        pagamento.setUsuario(usuario);
        pagamento.setPrestadorComunidade(vinculo);
        pagamento.setValor(VALOR_MENSAL);
        pagamento.setCompetencia(competencia);
        pagamento.setDataVencimento(dataVencimento);

        pagamento.setStatus(StatusPagamento.PENDENTE);

        pagamento.setTipoChavePixDestino(
                vinculo.getTipoChavePix());

        pagamento.setChavePixDestino(
                vinculo.getChavePix());

        pagamento.setDataPagamento(null);

        return pagamentoRepository.save(pagamento);
    }

    // Consultar pagamento pelo ID
    @Transactional(readOnly = true)
    public PagamentoMensal consultar(Long pagamentoId) {

        return pagamentoRepository
                .findById(pagamentoId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Pagamento não encontrado"));
    }

    // Listar pagamentos de um usuário
    @Transactional(readOnly = true)
    public List<PagamentoMensal> listarPorUsuario(
            Long usuarioId) {

        if (usuarioId == null
                || !usuarioRepository.existsById(usuarioId)) {

            throw new RuntimeException(
                    "Usuário não encontrado");
        }

        return pagamentoRepository
                .findByUsuario_IdOrderByCompetenciaDesc(
                        usuarioId);
    }

    // Confirmar pagamento manualmente
    @Transactional
    public PagamentoMensal confirmarPagamento(
            Long pagamentoId,
            Long prestadorId) {

        if (prestadorId == null) {
            throw new RuntimeException(
                    "O prestador é obrigatório");
        }

        PagamentoMensal pagamento = pagamentoRepository
                .findById(pagamentoId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Pagamento não encontrado"));

        Long prestadorResponsavelId = pagamento
                .getPrestadorComunidade()
                .getPrestador()
                .getId();

        if (!prestadorResponsavelId.equals(prestadorId)) {
            throw new RuntimeException(
                    "Este pagamento não pertence ao prestador informado");
        }

        if (pagamento.getStatus() == StatusPagamento.PAGO) {
            return pagamento;
        }

        if (pagamento.getStatus() != StatusPagamento.PENDENTE) {
            throw new RuntimeException(
                    "Somente pagamentos pendentes podem ser confirmados");
        }

        pagamento.setStatus(StatusPagamento.PAGO);
        pagamento.setDataPagamento(LocalDateTime.now());

        return pagamentoRepository.save(pagamento);
    }

    // Listar pagamentos de um usuário por competência
    @Transactional(readOnly = true)
    public List<PagamentoMensal> listarPorUsuarioECompetencia(
            Long usuarioId,
            LocalDate competencia) {

        if (usuarioId == null
                || !usuarioRepository.existsById(usuarioId)) {

            throw new RuntimeException(
                    "Usuário não encontrado");
        }

        if (competencia == null) {
            throw new RuntimeException(
                    "A competência é obrigatória");
        }

        return pagamentoRepository
                .findByUsuario_IdAndCompetencia(
                        usuarioId,
                        competencia.withDayOfMonth(1)
                );
    }
}
