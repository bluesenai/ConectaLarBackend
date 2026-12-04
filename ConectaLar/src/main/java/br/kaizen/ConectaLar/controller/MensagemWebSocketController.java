
package br.kaizen.ConectaLar.controller;

import br.kaizen.ConectaLar.DTO.MensagemRequest;
import br.kaizen.ConectaLar.config.ChatPrincipal;
import br.kaizen.ConectaLar.service.MensagemService;

import java.security.Principal;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.stereotype.Controller;

@Controller
public class MensagemWebSocketController {

    private final MensagemService mensagemService;

    public MensagemWebSocketController(
            MensagemService mensagemService) {
        this.mensagemService = mensagemService;
    }

    @MessageMapping("/mensagem/enviar")
    public void enviarMensagem(
            MensagemRequest request,
            Principal principal) {

        if (!(principal instanceof ChatPrincipal chatPrincipal)) {
            throw new RuntimeException(
                    "Usuário não autenticado no chat");
        }

        if (request == null
                || request.getTexto() == null
                || request.getTexto().trim().isEmpty()) {

            throw new RuntimeException(
                    "A mensagem não pode estar vazia");
        }

        if ("MORADOR".equals(chatPrincipal.tipo())) {

            mensagemService.enviarMensagem(
                    chatPrincipal.id(),
                    request.getTexto()
            );

        } else if ("PRESTADOR".equals(chatPrincipal.tipo())) {

            if (request.getComunidadeId() == null) {
                throw new RuntimeException(
                        "Informe a comunidade");
            }

            mensagemService.enviarMensagemPrestador(
                    chatPrincipal.id(),
                    request.getComunidadeId(),
                    request.getTexto()
            );

        } else {
            throw new RuntimeException(
                    "Perfil não autorizado a enviar mensagens");
        }
    }
}
