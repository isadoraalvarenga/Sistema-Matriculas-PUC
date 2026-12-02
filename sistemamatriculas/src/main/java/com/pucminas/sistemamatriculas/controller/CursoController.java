package com.pucminas.sistemamatriculas.controller;

import com.pucminas.sistemamatriculas.model.Curso;
import com.pucminas.sistemamatriculas.service.CursoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/secretaria/cursos")
@RequiredArgsConstructor
public class CursoController {

    private final CursoService service;

    @GetMapping
    public List<Curso> listar() { return service.listar(); }

    @PostMapping
    public Curso criar(@RequestBody Curso c) { return service.criar(c); }

    @PutMapping("/{id}")
    public Curso atualizar(@PathVariable String id, @RequestBody Curso c) { return service.atualizar(id, c); }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable String id) {
        service.remover(id);
        return ResponseEntity.noContent().build();
    }
}