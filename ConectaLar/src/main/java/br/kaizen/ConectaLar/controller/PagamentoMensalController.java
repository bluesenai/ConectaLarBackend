
package br.kaizen.ConectaLar.controller;

import br.kaizen.ConectaLar.DTO.ConfirmarPagamentoRequest;
import br.kaizen.ConectaLar.DTO.PagamentoMensalRequest;
import br.kaizen.ConectaLar.DTO.PagamentoMensalResponse;
import br.kaizen.ConectaLar.model.PagamentoMensal;
import br.kaizen.ConectaLar.service.PagamentoMensalService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/pagamento")
public class PagamentoMensalController {

    private final PagamentoMensalService pagamentoService;

    public PagamentoMensalController(
            PagamentoMensalService pagamentoService) {
        this.pagamentoService = pagamentoService;
    }

    // Criar mensalidade
    @PostMapping("/mensal")
    public ResponseEntity<?> criarMensalidade(
            @RequestBody PagamentoMensalRequest request) {

        try {
            if (request.getCompetencia() == null) {
                return ResponseEntity.badRequest().body(
                        Map.of("erro",
                                "A competência é obrigatória")
                );
            }

            LocalDate vencimento = request.getCompetencia()
                    .withDayOfMonth(10);

            PagamentoMensal pagamento =
                    pagamentoService.criarMensalidade(
                            request.getUsuarioId(),
                            request.getPrestadorComunidadeId(),
                            request.getCompetencia(),
                            vencimento
                    );

            return ResponseEntity.ok(
                    converterParaResponse(pagamento)
            );

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(
                    Map.of("erro", e.getMessage())
            );
        }
    }

    // Consultar pagamento pelo ID
    @GetMapping("/{pagamentoId}")
    public ResponseEntity<?> consultar(
            @PathVariable Long pagamentoId) {

        try {
            PagamentoMensal pagamento =
                    pagamentoService.consultar(pagamentoId);

            return ResponseEntity.ok(
                    converterParaResponse(pagamento)
            );

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(
                    Map.of("erro", e.getMessage())
            );
        }
    }

    // Listar pagamentos de um usuário
    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<?> listarPorUsuario(
            @PathVariable Long usuarioId) {

        try {
            List<PagamentoMensalResponse> pagamentos =
                    pagamentoService.listarPorUsuario(usuarioId)
                            .stream()
                            .map(this::converterParaResponse)
                            .toList();

            return ResponseEntity.ok(pagamentos);

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(
                    Map.of("erro", e.getMessage())
            );
        }
    }

    // Confirmar pagamento manualmente
    @PatchMapping("/{pagamentoId}/confirmar")
    public ResponseEntity<?> confirmarPagamento(
            @PathVariable Long pagamentoId,
            @RequestBody ConfirmarPagamentoRequest request) {

        try {
            if (request.getPrestadorId() == null) {
                return ResponseEntity.badRequest().body(
                        Map.of("erro",
                                "O prestador é obrigatório")
                );
            }

            PagamentoMensal pagamento =
                    pagamentoService.confirmarPagamento(
                            pagamentoId,
                            request.getPrestadorId()
                    );

            return ResponseEntity.ok(
                    converterParaResponse(pagamento)
            );

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(
                    Map.of("erro", e.getMessage())
            );
        }
    }

    // Cancelar pagamento pendente
    @PatchMapping("/{pagamentoId}/cancelar")
    public ResponseEntity<?> cancelarPagamento(
            @PathVariable Long pagamentoId) {

        try {
            PagamentoMensal pagamento =
                    pagamentoService.cancelarPagamento(
                            pagamentoId
                    );

            return ResponseEntity.ok(
                    converterParaResponse(pagamento)
            );

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(
                    Map.of("erro", e.getMessage())
            );
        }
    }

    // Listar pagamentos de um usuário por competência
    // Exemplo de competência: 2026-12
    @GetMapping(
            "/usuario/{usuarioId}/competencia/{competencia}"
    )
    public ResponseEntity<?> listarPorCompetencia(
            @PathVariable Long usuarioId,
            @PathVariable String competencia) {

        try {
            LocalDate dataCompetencia =
                    LocalDate.parse(competencia + "-01");

            List<PagamentoMensal> pagamentos =
                    pagamentoService.listarPorUsuarioECompetencia(
                            usuarioId,
                            dataCompetencia
                    );

            List<PagamentoMensalResponse> respostas =
                    pagamentos.stream()
                            .map(this::converterParaResponse)
                            .toList();

            return ResponseEntity.ok(respostas);

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(
                    Map.of("erro", e.getMessage())
            );
        }
    }

    // Converter entidade para resposta
    private PagamentoMensalResponse converterParaResponse(
            PagamentoMensal pagamento) {

        PagamentoMensalResponse response =
                new PagamentoMensalResponse();

        response.setId(pagamento.getId());
        response.setValor(pagamento.getValor());
        response.setCompetencia(
                pagamento.getCompetencia()
        );
        response.setDataVencimento(
                pagamento.getDataVencimento()
        );
        response.setStatus(pagamento.getStatus());

        response.setTipoChavePix(
                pagamento.getTipoChavePixDestino()
        );

        response.setChavePix(
                pagamento.getChavePixDestino()
        );

        response.setNomePrestador(
                pagamento.getPrestadorComunidade()
                        .getPrestador()
                        .getNome()
        );

        return response;
    }
}