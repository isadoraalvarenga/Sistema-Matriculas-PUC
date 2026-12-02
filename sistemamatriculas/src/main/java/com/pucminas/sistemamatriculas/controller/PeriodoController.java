package com.pucminas.sistemamatriculas.controller;

import com.pucminas.sistemamatriculas.model.PeriodoMatricula;
import com.pucminas.sistemamatriculas.service.PeriodoService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/secretaria/periodos")
@RequiredArgsConstructor
public class PeriodoController {

    private final PeriodoService service;

    @GetMapping
    public List<PeriodoMatricula> listar() { return service.listar(); }

    @PostMapping
    public PeriodoMatricula abrir(@RequestBody PeriodoMatricula p) { return service.abrir(p); }

    @PostMapping("/{id}/encerrar")
    public PeriodoMatricula encerrar(@PathVariable String id) { return service.encerrar(id); }
}