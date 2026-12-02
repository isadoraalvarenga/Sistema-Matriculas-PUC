package com.pucminas.sistemamatriculas.controller;

import com.pucminas.sistemamatriculas.dto.DisciplinaDTO;
import com.pucminas.sistemamatriculas.dto.MatriculaDTO;
import com.pucminas.sistemamatriculas.dto.MatriculaRequest;
import com.pucminas.sistemamatriculas.model.Cobranca;
import com.pucminas.sistemamatriculas.model.PeriodoMatricula;
import com.pucminas.sistemamatriculas.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/aluno")
@RequiredArgsConstructor
public class AlunoController {

    private final UsuarioService usuarioService;
    private final MatriculaService matriculaService;
    private final DisciplinaService disciplinaService;
    private final PeriodoService periodoService;
    private final CobrancaService cobrancaService;

    private String alunoId(Authentication auth) {
        return usuarioService.buscarPorLogin(auth.getName()).getId();
    }

    @GetMapping("/periodo")
    public ResponseEntity<PeriodoMatricula> periodo() {
        return periodoService.atual().map(ResponseEntity::ok).orElse(ResponseEntity.noContent().build());
    }

    @GetMapping("/disciplinas")
    public List<DisciplinaDTO> disciplinas() {
        return periodoService.atual()
            .map(p -> disciplinaService.listarAbertas(p.getSemestre()))
            .orElse(List.of());
    }

    @GetMapping("/matriculas")
    public List<MatriculaDTO> matriculas(Authentication auth) {
        return matriculaService.listarDoAluno(alunoId(auth));
    }

    @PostMapping("/matriculas")
    public MatriculaDTO matricular(@RequestBody MatriculaRequest req, Authentication auth) {
        return matriculaService.matricular(alunoId(auth), req.disciplinaId(), req.tipo());
    }

    @DeleteMapping("/matriculas/{id}")
    public ResponseEntity<Void> cancelar(@PathVariable String id, Authentication auth) {
        matriculaService.cancelar(alunoId(auth), id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/cobrancas")
    public List<Cobranca> cobrancas(Authentication auth) {
        return cobrancaService.listarDoAluno(alunoId(auth));
    }
}