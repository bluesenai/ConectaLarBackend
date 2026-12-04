
package br.kaizen.ConectaLar.security;

import br.kaizen.ConectaLar.model.Administrador;
import br.kaizen.ConectaLar.model.PrestadorServico;
import br.kaizen.ConectaLar.model.Usuario;

import br.kaizen.ConectaLar.repository.AdministradorRepository;
import br.kaizen.ConectaLar.repository.PrestadorServicoRepository;
import br.kaizen.ConectaLar.repository.UsuarioRepository;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final AdministradorRepository administradorRepository;
    private final PrestadorServicoRepository prestadorRepository;
    private final UsuarioRepository usuarioRepository;

    public JwtAuthenticationFilter(
            JwtService jwtService,
            AdministradorRepository administradorRepository,
            PrestadorServicoRepository prestadorRepository,
            UsuarioRepository usuarioRepository) {

        this.jwtService = jwtService;
        this.administradorRepository = administradorRepository;
        this.prestadorRepository = prestadorRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String authorization = request.getHeader("Authorization");

        if (authorization != null
                && authorization.startsWith("Bearer ")) {

            String token = authorization.substring(7);

            if (!jwtService.validarToken(token)) {
                responderNaoAutorizado(response);
                return;
            }

            String email;
            String tipo;

            try {
                email = jwtService.obterEmail(token);
                tipo = jwtService.obterTipo(token);
            } catch (RuntimeException e) {
                responderNaoAutorizado(response);
                return;
            }

            if ("ADMINISTRADOR".equals(tipo)) {

                Long administradorId;

                try {
                    administradorId =
                            jwtService.obterAdministradorId(token);
                } catch (RuntimeException e) {
                    responderNaoAutorizado(response);
                    return;
                }

                Optional<Administrador> resultado =
                        administradorRepository.findById(administradorId);

                if (resultado.isEmpty()) {
                    responderNaoAutorizado(response);
                    return;
                }

                Administrador administrador = resultado.get();

                if (!administrador.isAtivo()
                        || !administrador.getEmail()
                                .equalsIgnoreCase(email)) {
                    responderNaoAutorizado(response);
                    return;
                }

                autenticar(
                        administrador.getEmail(),
                        "ROLE_ADMINISTRADOR"
                );

            } else if ("PRESTADOR".equals(tipo)) {

                Long prestadorId;

                try {
                    prestadorId =
                            jwtService.obterPrestadorId(token);
                } catch (RuntimeException e) {
                    responderNaoAutorizado(response);
                    return;
                }

                Optional<PrestadorServico> resultado =
                        prestadorRepository.findById(prestadorId);

                if (resultado.isEmpty()) {
                    responderNaoAutorizado(response);
                    return;
                }

                PrestadorServico prestador = resultado.get();

                if (!prestador.getEmail().equalsIgnoreCase(email)) {
                    responderNaoAutorizado(response);
                    return;
                }

                autenticar(
                        prestador.getEmail(),
                        "ROLE_PRESTADOR"
                );

            } else if ("MORADOR".equals(tipo)) {

                Long usuarioId;

                try {
                    usuarioId = jwtService.obterUsuarioId(token);
                } catch (RuntimeException e) {
                    responderNaoAutorizado(response);
                    return;
                }

                Optional<Usuario> resultado =
                        usuarioRepository.findById(usuarioId);

                if (resultado.isEmpty()) {
                    responderNaoAutorizado(response);
                    return;
                }

                Usuario usuario = resultado.get();

                if (!usuario.getEmail().equalsIgnoreCase(email)) {
                    responderNaoAutorizado(response);
                    return;
                }

                autenticar(
                        usuario.getEmail(),
                        "ROLE_MORADOR"
                );

            } else {
                responderNaoAutorizado(response);
                return;
            }
        }

        filterChain.doFilter(request, response);
    }

    private void autenticar(String email, String autoridade) {

        var autenticacao =
                new UsernamePasswordAuthenticationToken(
                        email,
                        null,
                        List.of(new SimpleGrantedAuthority(autoridade))
                );

        SecurityContextHolder.getContext()
                .setAuthentication(autenticacao);
    }

    private void responderNaoAutorizado(
            HttpServletResponse response) throws IOException {

        SecurityContextHolder.clearContext();
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        response.getWriter().write(
                "{\"mensagem\":\"Token inválido ou usuário não encontrado.\"}"
        );
    }
}
