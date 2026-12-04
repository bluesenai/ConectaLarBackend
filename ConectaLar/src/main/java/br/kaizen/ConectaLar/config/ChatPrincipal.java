
package br.kaizen.ConectaLar.config;

import java.security.Principal;

public record ChatPrincipal(
        String tipo,
        Long id,
        String email
) implements Principal {

    @Override
    public String getName() {
        return email;
    }
}
