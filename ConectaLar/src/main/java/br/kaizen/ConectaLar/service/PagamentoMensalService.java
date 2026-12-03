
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

        // A competência deve ser o primeiro dia do mês.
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

        // O usuário só pode pagar pela própria comunidade.
        if (usuario.getComunidade() == null
                || vinculo.getComunidade() == null
                || !Objects.equals(
                        usuario.getComunidade().getId(),
                        vinculo.getComunidade().getId())) {

            throw new RuntimeException(
                    "O prestador não atende à comunidade deste usuário");
        }

        // Verifica se já existe mensalidade para esse mês.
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

    @Transactional(readOnly = true)
    public PagamentoMensal consultar(Long pagamentoId) {

        return pagamentoRepository
                .findById(pagamentoId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Pagamento não encontrado"));
    }

    @Transactional(readOnly = true)
    public java.util.List<PagamentoMensal> listarPorUsuario(
            Long usuarioId) {

        if (!usuarioRepository.existsById(usuarioId)) {
            throw new RuntimeException(
                    "Usuário não encontrado");
        }

        return pagamentoRepository
                .findByUsuario_IdOrderByCompetenciaDesc(usuarioId);
    }
    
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
 public PagamentoMensal cancelarPagamento(Long pagamentoId) {

    PagamentoMensal pagamento = pagamentoRepository
            .findById(pagamentoId)
            .orElseThrow(() ->
                    new RuntimeException("Pagamento não encontrado"));

    if (pagamento.getStatus() == StatusPagamento.PAGO) {
        throw new RuntimeException(
                "Não é possível cancelar um pagamento já realizado");
    }

    if (pagamento.getStatus() == StatusPagamento.CANCELADO) {
        return pagamento;
    }

    pagamento.setStatus(StatusPagamento.CANCELADO);

    return pagamentoRepository.save(pagamento);
 }
 public List<PagamentoMensal> listarPorUsuarioECompetencia(
        Long usuarioId,
        LocalDate competencia) {

    if (usuarioId == null || competencia == null) {
        throw new RuntimeException(
                "O usuário e a competência são obrigatórios");
    }

    LocalDate competenciaNormalizada =
            competencia.withDayOfMonth(1);

    return pagamentoRepository
            .findByUsuario_IdAndCompetencia(
                    usuarioId,
                    competenciaNormalizada);
}
 public List<PagamentoMensal> listarPorUsuarioECompetencia(
        Long usuarioId,
        LocalDate competencia) {

    if (usuarioId == null) {
        throw new RuntimeException(
                "O usuário é obrigatório"
        );
    }

    if (competencia == null) {
        throw new RuntimeException(
                "A competência é obrigatória"
        );
    }

    return pagamentoMensalRepository
            .findByUsuario_IdAndCompetencia(
                    usuarioId,
                    competencia.withDayOfMonth(1)
            );
}
}
