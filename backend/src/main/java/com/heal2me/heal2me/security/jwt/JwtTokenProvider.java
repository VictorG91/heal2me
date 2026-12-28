package com.heal2me.heal2me.security.jwt;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Locale;
import java.util.Optional;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.User;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class JwtTokenProvider {

    private final SecretKey secretKey;
    private final long expirationMs;

    public JwtTokenProvider(@Value("${jwt.secret:}") String secret, @Value("${jwt.expiration}") long expirationMs) {
        this.secretKey = buildKey(secret);
        this.expirationMs = expirationMs;
    }

    public String createToken(String dni, String role) {
        Date now = new Date();
        return Jwts.builder()
                .setSubject(dni)
                .claim("role", role)
                .setIssuedAt(now)
                .setExpiration(new Date(now.getTime() + expirationMs))
                .signWith(secretKey, SignatureAlgorithm.HS512)
                .compact();
    }

    /** Devuelve la autenticación del token, o vacío si no es válido o ha caducado. */
    public Optional<Authentication> authenticate(String token) {
        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(secretKey)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
            String role = claims.get("role", String.class);
            if (role == null) {
                return Optional.empty();
            }
            User user = new User(claims.getSubject(), "",
                    AuthorityUtils.createAuthorityList("ROLE_" + role.toUpperCase(Locale.ROOT)));
            return Optional.of(new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities()));
        } catch (JwtException | IllegalArgumentException e) {
            log.debug("Token rechazado: {}", e.getMessage());
            return Optional.empty();
        }
    }

    private static SecretKey buildKey(String secret) {
        if (secret.isBlank()) {
            log.warn("JWT_SECRET no está definido: se usa una clave aleatoria y las sesiones se pierden al reiniciar");
            return Keys.secretKeyFor(SignatureAlgorithm.HS512);
        }
        // HS512 exige una clave de 64 bytes como mínimo; con menos, la aplicación no arranca
        byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 64) {
            throw new IllegalStateException("JWT_SECRET debe tener al menos 64 caracteres");
        }
        return Keys.hmacShaKeyFor(bytes);
    }
}
