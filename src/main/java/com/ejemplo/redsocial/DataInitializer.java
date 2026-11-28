package com.ejemplo.redsocial;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.ejemplo.redsocial.model.Usuario;
import com.ejemplo.redsocial.repository.UsuarioRepository;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        crearSiNoExiste("Administrador General", "admin", "1234", "ADMIN");
        crearSiNoExiste("Operador de Campo", "trabajador", "1234", "TRABAJADOR");
        crearSiNoExiste("Ciudadano Vecino", "usuario", "1234", "USUARIO");

        System.out.println(">>> Cuentas base creadas: ADMIN (admin/1234), TRABAJADOR (trabajador/1234), USUARIO (usuario/1234) <<<");
    }

    private void crearSiNoExiste(String nombre, String user, String clave, String rol) {
        if (usuarioRepository.findByUser(user).isEmpty()) {
            // La contraseña se guarda cifrada con BCrypt
            usuarioRepository.save(new Usuario(nombre, user, passwordEncoder.encode(clave), rol));
        }
    }
}
