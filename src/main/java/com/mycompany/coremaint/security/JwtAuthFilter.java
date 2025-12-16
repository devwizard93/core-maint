package com.mycompany.coremaint.security;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    // 🔑 Dependencias: utilidad de JWT y servicio para cargar usuario
    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;

    public JwtAuthFilter(JwtUtil jwtUtil, UserDetailsService userDetailsService) {
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
    }

    // 🛠 Método principal que se ejecuta en **cada petición HTTP**
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        // 🔹 Obtiene el header "Authorization"
        String authHeader = request.getHeader("Authorization");

        // 🔹 Verifica que exista y comience con "Bearer "
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            try {
                // 🔹 Extrae el token del header
                String token = authHeader.substring(7);

                // 🔹 Extrae el username del token
                String username = jwtUtil.extractUsername(token);

                // 🔹 Si hay username y no hay autenticación previa en el contexto
                if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {

                    // 🔹 Carga los datos completos del usuario desde la base de datos
                    UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                    // 🔹 Verifica que el token sea válido
                    if (jwtUtil.isTokenValid(token)) {

                        // 🔹 Crea un token de autenticación con roles
                        UsernamePasswordAuthenticationToken authToken =
                                new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());

                        // 🔹 Agrega detalles adicionales de la petición (IP, sesión, etc.)
                        authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                        // 🔹 Guarda la autenticación en el contexto de Spring Security
                        SecurityContextHolder.getContext().setAuthentication(authToken);
                    }
                }

            } catch (JwtException e) {
                // 🔴 Si el token es inválido o expirado, responde 401
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write("Token inválido o expirado");
                return;
            }
        }

        // 🔹 Continúa con el siguiente filtro de la cadena
        filterChain.doFilter(request, response);
    }
}
