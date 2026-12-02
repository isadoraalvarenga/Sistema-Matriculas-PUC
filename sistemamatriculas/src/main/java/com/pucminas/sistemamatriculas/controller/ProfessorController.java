package com.pucminas.sistemamatriculas.controller;

import com.pucminas.sistemamatriculas.dto.AlunoDTO;
import com.pucminas.sistemamatriculas.dto.DisciplinaDTO;
import com.pucminas.sistemamatriculas.service.DisciplinaService;
import com.pucminas.sistemamatriculas.service.MatriculaService;
import com.pucminas.sistemamatriculas.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/professor")
@RequiredArgsConstructor
public class ProfessorController {

    private final UsuarioService usuarioService;
    private final DisciplinaService disciplinaService;
    private final MatriculaService matriculaService;

    @GetMapping("/disciplinas")
    public List<DisciplinaDTO> minhasDisciplinas(Authentication auth) {
        return disciplinaService.listarDoProfessor(usuarioService.buscarPorLogin(auth.getName()).getId());
    }

    @GetMapping("/disciplinas/{id}/alunos")
    public List<AlunoDTO> alunos(@PathVariable String id, Authentication auth) {
        return matriculaService.alunosDaDisciplina(usuarioService.buscarPorLogin(auth.getName()).getId(), id);
    }
}