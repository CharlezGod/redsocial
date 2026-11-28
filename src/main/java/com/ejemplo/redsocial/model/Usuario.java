package com.ejemplo.redsocial.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String nombre;

    // Nombre físico "username" en la BD para evitar la palabra reservada USER de PostgreSQL
    @NotBlank
    @Column(name = "username", unique = true, nullable = false)
    private String user;

    // Guarda el hash BCrypt de la contraseña (60 caracteres), nunca el texto original
    @NotBlank
    @Column(nullable = false, length = 100)
    private String pass;

    private String rol;

    public Usuario() {}

    public Usuario(String nombre, String user, String pass, String rol) {
        this.nombre = nombre;
        this.user = user;
        this.pass = pass;
        this.rol = rol;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getUser() { return user; }
    public void setUser(String user) { this.user = user; }

    public String getPass() { return pass; }
    public void setPass(String pass) { this.pass = pass; }

    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }
}
