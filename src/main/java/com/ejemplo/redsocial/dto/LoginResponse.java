package com.ejemplo.redsocial.dto;

/** Respuesta del inicio de sesión: el token y los datos que necesita la interfaz. */
public record LoginResponse(String token, String nombre, String user, String rol, long expiraEnSegundos) { }
