package com.mycompany.coremaint.service;

import com.mycompany.coremaint.model.User;
import com.mycompany.coremaint.repository.UserRepository;
import com.mycompany.coremaint.security.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class AuthService {

    private final UserRepository repo;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authManager;
    private final JwtUtil jwtUtil;
    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);


    public AuthService(UserRepository repo, PasswordEncoder encoder, AuthenticationManager authManager, JwtUtil jwtUtil) {
        this.repo = repo;
        this.encoder = encoder;
        this.authManager = authManager;
        this.jwtUtil = jwtUtil;
    }

    public String register(User user) {
        if (repo.findByUsername(user.getUsername()).isPresent()) {
            return "El usuario ya existe";
        }

        user.setPassword(encoder.encode(user.getPassword()));
        user.setRole("USER");
        repo.save(user);
        logger.info("PasswordEncode: {}", user.getPassword());
        return "Usuario registrado correctamente";
    }

    public Map<String, String> login(User user) {
        Authentication authentication = authManager.authenticate
                (new UsernamePasswordAuthenticationToken(user.getUsername(), user.getPassword())
                        //Revisa si el usuario y la contraseña son correctas
                        //Toma el username y password enviados.
                        //Busca al usuario en la base de datos.
                        //Valida la contraseña.
                        //Si es correcto → devuelve un objeto Authentication autenticado.
                        //Si es incorrecto → lanza una excepción
        );

        if (authentication.isAuthenticated()) {
            // ✅ Obtiene los detalles del usuario autenticado
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();

            // ✅ Genera el token con roles y username
            String token = jwtUtil.generateToken(userDetails);

            return Map.of(
                    "message", "Login correcto",
                    "token", token
            );
        }

        return Map.of("message", "Login fallido");
    }
}
