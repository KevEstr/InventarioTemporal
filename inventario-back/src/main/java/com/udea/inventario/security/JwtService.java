package com.udea.inventario.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.function.Function;

/**
 * Emite y valida tokens JWT firmados con HMAC-SHA256. El sujeto del token es el correo
 * del usuario y se incluye su identificador como reclamación adicional.
 */
@Service
public class JwtService {

    private final SecretKey signingKey;
    private final long expirationMillis;

    public JwtService(
            @Value("${inventario.security.jwt.secret}") String secret,
            @Value("${inventario.security.jwt.expiration-ms:86400000}") long expirationMillis) {
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        if (keyBytes.length < 32) {
            throw new IllegalStateException(
                    "La clave JWT debe tener al menos 32 bytes (256 bits) para HMAC-SHA256");
        }
        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
        this.expirationMillis = expirationMillis;
    }

    /** Genera un token para el usuario dado. */
    public String generarToken(String correo, Long usuarioId) {
        Date ahora = new Date();
        Date expira = new Date(ahora.getTime() + expirationMillis);
        return Jwts.builder()
                .subject(correo)
                .claim("uid", usuarioId)
                .issuedAt(ahora)
                .expiration(expira)
                .signWith(signingKey)
                .compact();
    }

    public String extraerCorreo(String token) {
        return extraerClaim(token, Claims::getSubject);
    }

    public boolean esValido(String token, String correoEsperado) {
        try {
            String correo = extraerCorreo(token);
            return correo.equalsIgnoreCase(correoEsperado) && !estaExpirado(token);
        } catch (Exception ex) {
            return false;
        }
    }

    private boolean estaExpirado(String token) {
        return extraerClaim(token, Claims::getExpiration).before(new Date());
    }

    private <T> T extraerClaim(String token, Function<Claims, T> resolver) {
        Claims claims = Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return resolver.apply(claims);
    }
}
