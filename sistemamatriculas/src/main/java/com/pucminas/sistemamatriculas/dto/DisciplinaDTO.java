package com.pucminas.sistemamatriculas.dto;

import com.pucminas.sistemamatriculas.model.StatusDisciplina;

public record DisciplinaDTO(String id, String nome, String codigo, int creditos,
                            String cursoId, String professorId, String professorNome,
                            String semestre, StatusDisciplina status, long inscritos, int vagas) { }