
package br.kaizen.ConectaLar.controller;

import br.kaizen.ConectaLar.DTO.MensagemResponse;
import br.kaizen.ConectaLar.model.PrestadorServico;
import br.kaizen.ConectaLar.repository.PrestadorServicoRepository;
import br.kaizen.ConectaLar.service.MensagemService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import br.kaizen.ConectaLar.model.Usuario;
import br.kaizen.ConectaLar.repository.UsuarioRepository;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/mensagem")
public class MensagemController {

    private final MensagemService mensagemService;
    private final PrestadorServicoRepository prestadorRepository;
    private final UsuarioRepository usuarioRepository;

    public MensagemController(
        MensagemService mensagemService,
        PrestadorServicoRepository prestadorRepository,
        UsuarioRepository usuarioRepository) {

    this.mensagemService = mensagemService;
    this.prestadorRepository = prestadorRepository;
    this.usuarioRepository = usuarioRepository;
}

   
@PostMapping("/enviar")
public ResponseEntity<?> enviarMensagem(
        @RequestParam String texto,
        Authentication authentication) {

    try {
        Usuario usuario = usuarioRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new RuntimeException("Morador não encontrado"));

        MensagemResponse mensagem =
                mensagemService.enviarMensagem(
                        usuario.getId(),
                        texto);

        return ResponseEntity.ok(mensagem);

    } catch (RuntimeException e) {
        return ResponseEntity.badRequest()
                .body(Map.of("erro", e.getMessage()));
    }
}

@GetMapping("/listar")
public ResponseEntity<?> listarMensagens(
        Authentication authentication) {

    try {
        Usuario usuario = usuarioRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new RuntimeException("Morador não encontrado"));

        List<MensagemResponse> mensagens =
                mensagemService.buscarMensagens(usuario.getId());

        return ResponseEntity.ok(mensagens);

    } catch (RuntimeException e) {
        return ResponseEntity.badRequest()
                .body(Map.of("erro", e.getMessage()));
    }
}

    @PostMapping("/prestador/enviar")
    public ResponseEntity<?> enviarMensagemPrestador(
            @RequestParam Long comunidadeId,
            @RequestParam String texto,
            Authentication authentication) {

        try {
            PrestadorServico prestador =
                    prestadorRepository.findByEmail(authentication.getName())
                            .orElseThrow(() ->
                                    new RuntimeException(
                                            "Prestador não encontrado"));

            MensagemResponse mensagem =
                    mensagemService.enviarMensagemPrestador(
                            prestador.getId(),
                            comunidadeId,
                            texto);

            return ResponseEntity.ok(mensagem);

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("erro", e.getMessage()));
        }
    }


    @GetMapping("/prestador/listar")
    public ResponseEntity<?> listarMensagensPrestador(
            @RequestParam Long comunidadeId,
            Authentication authentication) {

        try {
            PrestadorServico prestador =
                    prestadorRepository.findByEmail(authentication.getName())
                            .orElseThrow(() ->
                                    new RuntimeException(
                                            "Prestador não encontrado"));

            List<MensagemResponse> mensagens =
                    mensagemService.buscarMensagensPrestador(
                            prestador.getId(),
                            comunidadeId);

            return ResponseEntity.ok(mensagens);

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("erro", e.getMessage()));
        }
    }
}
