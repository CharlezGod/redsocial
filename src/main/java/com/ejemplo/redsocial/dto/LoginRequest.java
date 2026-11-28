package com.ejemplo.redsocial.dto;

import jakarta.validation.constraints.NotBlank;

public class LoginRequest {

    @NotBlank(message = "El usuario es obligatorio.")
    private String user;

    @NotBlank(message = "La contraseña es obligatoria.")
    private String pass;

    public String getUser() { return user; }
    public void setUser(String user) { this.user = user; }

    public String getPass() { return pass; }
    public void setPass(String pass) { this.pass = pass; }
}
