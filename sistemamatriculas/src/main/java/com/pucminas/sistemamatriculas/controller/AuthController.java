package com.pucminas.sistemamatriculas.controller;

import com.pucminas.sistemamatriculas.model.Usuario;
import com.pucminas.sistemamatriculas.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UsuarioService usuarioService;

    @GetMapping("/me")
    public Usuario me(Authentication auth) {
        return usuarioService.buscarPorLogin(auth.getName());
    }
}