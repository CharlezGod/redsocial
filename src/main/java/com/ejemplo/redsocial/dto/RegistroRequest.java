package com.ejemplo.redsocial.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Datos que envía el formulario de registro. Las reglas de validación (Avance 3) viven aquí,
 * porque la entidad Usuario ahora guarda la contraseña ya cifrada (BCrypt).
 * El campo "rol" se acepta pero se ignora: toda cuenta nueva se crea como USUARIO.
 */
public class RegistroRequest {

    @NotBlank(message = "El nombre completo es obligatorio.")
    @Size(max = 100, message = "El nombre no puede superar los 100 caracteres.")
    private String nombre;

    @NotBlank(message = "El usuario es obligatorio.")
    @Size(min = 3, max = 30, message = "El usuario debe tener entre 3 y 30 caracteres.")
    @Pattern(regexp = "^[A-Za-z0-9_.]*$", message = "El usuario solo puede tener letras, números, punto y guion bajo.")
    private String user;

    @NotBlank(message = "La contraseña es obligatoria.")
    @Size(min = 4, max = 50, message = "La contraseña debe tener entre 4 y 50 caracteres.")
    private String pass;

    private String rol;

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getUser() { return user; }
    public void setUser(String user) { this.user = user; }

    public String getPass() { return pass; }
    public void setPass(String pass) { this.pass = pass; }

    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }
}
