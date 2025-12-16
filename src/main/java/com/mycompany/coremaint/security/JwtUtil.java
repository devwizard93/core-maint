package com.mycompany.coremaint.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class JwtUtil {

    // 🔐 Clave usada para firmar los tokens (HS256)
    private static final String SECRET_KEY = "una_clave_secreta_larga_y_segura_para_firmar_el_token_123456789";

    // ⏳ Duración del token (1 hora)
    private static final long EXPIRATION_TIME = 1000 * 60 * 60;

    // 🔑 Convierte la clave secreta en un objeto Key válido para JWT
    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(SECRET_KEY.getBytes());
    }

    // 🟩 Genera un token JWT para un usuario, incluyendo sus roles
    public String generateToken(UserDetails userDetails) {

        // Obtiene los roles del usuario (ej: ["ROLE_ADMIN", "ROLE_USER"])
        List<String> roles = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());

        // 🛠 Construye el token:
        return Jwts.builder()
                .setSubject(userDetails.getUsername())  // username dentro del token
                .claim("roles", roles)                  // agrega los roles al token
                .setIssuedAt(new Date(System.currentTimeMillis()))            // fecha de creación
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))  // fecha de expiración
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)          // firma con HS256
                .compact();                                                  // crea el token final
    }

    // 🟦 Extrae el username desde un JWT válido
    public String extractUsername(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())  // usa la misma clave para verificarlo
                .build()
                .parseClaimsJws(token)           // valida y decodifica el token
                .getBody()
                .getSubject();                   // obtiene el "sub" = username
    }

    // 🟧 Extrae la lista de roles almacenados en el token
    public List<String> extractRoles(String token) {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();

        return claims.get("roles", List.class);  // devuelve ["ROLE_ADMIN", "ROLE_USER"]
    }

    // 🟥 Verifica que el token sea válido y no esté manipulado ni expirado
    public boolean isTokenValid(String token) {
        try {
            Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token);  // si falla, lanza excepción
            return true;                    // token válido
        } catch (JwtException e) {
            return false;                   // token inválido o expirado
        }
    }
}
