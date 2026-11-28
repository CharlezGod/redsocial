package com.ejemplo.redsocial.controller;

import java.util.Map;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ejemplo.redsocial.dto.LoginRequest;
import com.ejemplo.redsocial.dto.LoginResponse;
import com.ejemplo.redsocial.dto.RegistroRequest;
import com.ejemplo.redsocial.model.Usuario;
import com.ejemplo.redsocial.repository.UsuarioRepository;
import com.ejemplo.redsocial.security.JwtService;
import com.ejemplo.redsocial.validator.UsuarioValidator;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UsuarioValidator usuarioValidator;

    public AuthController(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder,
                          JwtService jwtService, UsuarioValidator usuarioValidator) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.usuarioValidator = usuarioValidator;
    }

    // Suma el validador personalizado a las anotaciones de RegistroRequest
    @InitBinder("registroRequest")
    public void configurarValidador(WebDataBinder binder) {
        binder.addValidators(usuarioValidator);
    }

    @PostMapping("/registro")
    public ResponseEntity<?> registrar(@Valid @RequestBody RegistroRequest solicitud) {
        if (usuarioRepository.findByUser(solicitud.getUser()).isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", "Ese nombre de usuario ya está ocupado."));
        }
        // La contraseña se guarda cifrada y toda cuenta nueva es USUARIO (el rol no lo elige el cliente)
        Usuario nuevo = new Usuario(solicitud.getNombre(), solicitud.getUser(),
                passwordEncoder.encode(solicitud.getPass()), "USUARIO");
        usuarioRepository.save(nuevo);
        return ResponseEntity.ok(Map.of("mensaje", "Cuenta creada correctamente."));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest solicitud) {
        Optional<Usuario> encontrado = usuarioRepository.findByUser(solicitud.getUser());

        if (encontrado.isEmpty() || !claveCorrecta(encontrado.get(), solicitud.getPass())) {
            return ResponseEntity.status(401).body(Map.of("mensaje", "Usuario o contraseña incorrectos."));
        }

        Usuario usuario = encontrado.get();
        String token = jwtService.generarToken(usuario);
        return ResponseEntity.ok(new LoginResponse(token, usuario.getNombre(), usuario.getUser(),
                usuario.getRol(), jwtService.getSegundosDeVida()));
    }

    private boolean claveCorrecta(Usuario usuario, String claveIngresada) {
        String guardada = usuario.getPass();
        if (guardada == null) {
            return false;
        }
        // Cuenta con la contraseña ya cifrada (hash BCrypt)
        if (guardada.startsWith("$2")) {
            return passwordEncoder.matches(claveIngresada, guardada);
        }
        // Cuenta antigua con la contraseña en texto plano: se compara y se migra a BCrypt
        if (guardada.equals(claveIngresada)) {
            usuario.setPass(passwordEncoder.encode(claveIngresada));
            usuarioRepository.save(usuario);
            return true;
        }
        return false;
    }
}
