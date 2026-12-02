
package br.kaizen.ConectaLar.config;

import br.kaizen.ConectaLar.security.JwtService;

import java.util.List;

import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageDeliveryException;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

@Component
public class JwtStompInterceptor implements ChannelInterceptor {

    private final JwtService jwtService;

    public JwtStompInterceptor(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    public Message<?> preSend(
            Message<?> message,
            MessageChannel channel) {

        StompHeaderAccessor accessor =
                StompHeaderAccessor.wrap(message);

        if (StompCommand.CONNECT.equals(accessor.getCommand())) {

            String authorization =
                    accessor.getFirstNativeHeader("Authorization");

            if (authorization == null
                    || !authorization.startsWith("Bearer ")) {

                throw new MessageDeliveryException(
                        message,
                        "Token JWT não informado."
                );
            }

            String token = authorization.substring(7);

            if (!jwtService.validarToken(token)) {
                throw new MessageDeliveryException(
                        message,
                        "Token JWT inválido ou expirado."
                );
            }

            String tipo = jwtService.obterTipo(token);

            if (!"MORADOR".equals(tipo)
                    && !"PRESTADOR".equals(tipo)) {

                throw new MessageDeliveryException(
                        message,
                        "Este perfil não pode acessar o chat."
                );
            }

            String email = jwtService.obterEmail(token);

            var autenticacao =
                    new UsernamePasswordAuthenticationToken(
                            email,
                            null,
                            List.of(
                                    new SimpleGrantedAuthority(
                                            "ROLE_" + tipo
                                    )
                            )
                    );

            accessor.setUser(autenticacao);
        }

        return message;
    }
}
