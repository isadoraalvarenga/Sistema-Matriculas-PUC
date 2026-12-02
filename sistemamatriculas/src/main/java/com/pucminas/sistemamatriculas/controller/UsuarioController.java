package com.pucminas.sistemamatriculas.controller;

import com.pucminas.sistemamatriculas.model.Perfil;
import com.pucminas.sistemamatriculas.model.Usuario;
import com.pucminas.sistemamatriculas.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/secretaria/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService service;

    @GetMapping
    public List<Usuario> listar(@RequestParam(required = false) Perfil perfil) {
        return service.listar(perfil);
    }

    @PostMapping
    public Usuario criar(@RequestBody Usuario u) { return service.criar(u); }

    @PutMapping("/{id}")
    public Usuario atualizar(@PathVariable String id, @RequestBody Usuario u) { return service.atualizar(id, u); }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable String id) {
        service.remover(id);
        return ResponseEntity.noContent().build();
    }
}