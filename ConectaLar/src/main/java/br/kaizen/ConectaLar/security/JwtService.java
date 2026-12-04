
package br.kaizen.ConectaLar.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

    private final SecretKey chave;
    private final long validade;

    public JwtService(
            @Value("${jwt.secret}") String segredo,
            @Value("${jwt.expiration}") long validade) {

        byte[] bytes = segredo.getBytes(StandardCharsets.UTF_8);

        if (bytes.length < 32) {
            throw new IllegalArgumentException(
                    "A chave JWT deve ter pelo menos 32 bytes."
            );
        }

        this.chave = Keys.hmacShaKeyFor(bytes);
        this.validade = validade;
    }

    // Token de administrador
    public String gerarToken(Long administradorId, String email) {
        return gerarTokenComTipo(
                administradorId,
                email,
                "ADMINISTRADOR",
                "administradorId"
        );
    }

    // Token de prestador
    public String gerarTokenPrestador(Long prestadorId, String email) {
        return gerarTokenComTipo(
                prestadorId,
                email,
                "PRESTADOR",
                "prestadorId"
        );
    }

    // Token de morador
    public String gerarTokenMorador(Long usuarioId, String email) {
        return gerarTokenComTipo(
                usuarioId,
                email,
                "MORADOR",
                "usuarioId"
        );
    }

    // Geração compartilhada dos tokens
    private String gerarTokenComTipo(
            Long id,
            String email,
            String tipo,
            String claimId) {

        Date agora = new Date();
        Date expiracao = new Date(agora.getTime() + validade);

        return Jwts.builder()
                .subject(email)
                .claim(claimId, id)
                .claim("tipo", tipo)
                .issuedAt(agora)
                .expiration(expiracao)
                .signWith(chave)
                .compact();
    }

    private Claims obterClaims(String token) {
        return Jwts.parser()
                .verifyWith(chave)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String obterTipo(String token) {
        return obterClaims(token).get("tipo", String.class);
    }

    public boolean validarToken(String token) {
        try {
            Claims claims = obterClaims(token);

            String tipo = claims.get("tipo", String.class);
            String email = claims.getSubject();

            if (email == null || email.isBlank()) {
                return false;
            }

            if ("ADMINISTRADOR".equals(tipo)) {
                return claims.get("administradorId", Number.class) != null;
            }

            if ("PRESTADOR".equals(tipo)) {
                return claims.get("prestadorId", Number.class) != null;
            }

            if ("MORADOR".equals(tipo)) {
                return claims.get("usuarioId", Number.class) != null;
            }

            return false;

        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    public String obterEmail(String token) {
        return obterClaims(token).getSubject();
    }

    public Long obterAdministradorId(String token) {
        Number id = obterClaims(token)
                .get("administradorId", Number.class);

        return id.longValue();
    }

    public Long obterPrestadorId(String token) {
        Number id = obterClaims(token)
                .get("prestadorId", Number.class);

        return id.longValue();
    }

    public Long obterUsuarioId(String token) {
        Number id = obterClaims(token)
                .get("usuarioId", Number.class);

        return id.longValue();
    }
}
