package com.pucminas.sistemamatriculas.controller;

import com.pucminas.sistemamatriculas.dto.AtualizarNomeRequest;
import com.pucminas.sistemamatriculas.model.Usuario;
import com.pucminas.sistemamatriculas.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UsuarioService usuarioService;

    @GetMapping("/me")
    public Usuario me(Authentication auth) {
        return usuarioService.buscarPorLogin(auth.getName());
    }

    @PutMapping("/me")
    public Usuario atualizarNome(@RequestBody AtualizarNomeRequest req, Authentication auth) {
        return usuarioService.atualizarNome(auth.getName(), req.nome());
    }
}