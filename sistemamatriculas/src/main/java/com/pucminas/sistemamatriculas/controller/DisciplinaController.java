package com.pucminas.sistemamatriculas.controller;

import com.pucminas.sistemamatriculas.dto.DisciplinaDTO;
import com.pucminas.sistemamatriculas.model.Disciplina;
import com.pucminas.sistemamatriculas.service.DisciplinaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/secretaria/disciplinas")
@RequiredArgsConstructor
public class DisciplinaController {

    private final DisciplinaService service;

    @GetMapping
    public List<DisciplinaDTO> listar() { return service.listarTodas(); }

    @PostMapping
    public Disciplina criar(@RequestBody Disciplina d) { return service.criar(d); }

    @PutMapping("/{id}")
    public Disciplina atualizar(@PathVariable String id, @RequestBody Disciplina d) { return service.atualizar(id, d); }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable String id) {
        service.remover(id);
        return ResponseEntity.noContent().build();
    }
}